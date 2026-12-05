package com.careerforge.resume;

import com.careerforge.ai.AiException;
import com.careerforge.ai.AiTaskRunner;
import com.careerforge.jobs.JobService;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileRepository.Snapshot;
import com.careerforge.profile.ProfileService;
import com.careerforge.resume.ResumeDocument.Bullet;
import com.careerforge.resume.ResumeDocument.Item;
import com.careerforge.resume.ResumeDocument.Section;
import com.careerforge.resume.ResumeRepository.ResumeRow;
import com.careerforge.resume.ResumeRepository.VersionRow;
import com.careerforge.shared.AccountDataContributor;
import com.careerforge.shared.Ids;
import com.careerforge.shared.web.ApiException;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Résumé Studio: generate from a profile snapshot, version every change, render previews and exports. */
@Service
public class ResumeService implements AccountDataContributor {
    public static final String POLISH_JOB = "resume-polish";
    static final int MAX_FIT_ITERATIONS = 6;

    private final ResumeRepository repo;
    private final ProfileService profiles;
    private final ResumeGenerator generator;
    private final HtmlRenderer html;
    private final PdfRenderer pdf;
    private final DocxRenderer docx;
    private final JobService jobs;
    private final AiTaskRunner ai;
    private final Clock clock;
    private final org.springframework.transaction.support.TransactionTemplate tx;

    public ResumeService(ResumeRepository repo, ProfileService profiles, ResumeGenerator generator, HtmlRenderer html,
                         PdfRenderer pdf, DocxRenderer docx, JobService jobs, AiTaskRunner ai, Clock clock,
                         org.springframework.transaction.PlatformTransactionManager txManager) {
        this.tx = new org.springframework.transaction.support.TransactionTemplate(txManager);
        this.repo = repo;
        this.profiles = profiles;
        this.generator = generator;
        this.html = html;
        this.pdf = pdf;
        this.docx = docx;
        this.jobs = jobs;
        this.ai = ai;
        this.clock = clock;
    }

    public record GenerateCommand(UUID profileId, UUID trackId, String name, String targetTitle, String targetCompany,
                                  ResumeGenerator.Length length, String templateId, ResumeStyle style,
                                  List<String> sectionOrder, boolean aiPolish, boolean emailVerified) {}

    public record GenerateResult(ResumeView resume, VersionView version, List<String> warnings, int pageCount, UUID jobId) {}

    public record ResumeView(UUID id, String name, String targetTitle, String targetCompany, UUID currentVersionId,
                             Instant createdAt, Instant updatedAt, List<VersionSummary> versions) {}

    public record VersionSummary(UUID id, int versionNo, String origin, String templateId, UUID parentVersionId,
                                 String promptVersion, String aiModel, Instant generatedAt) {}

    public record VersionView(UUID id, UUID resumeId, int versionNo, String origin, UUID parentVersionId,
                              ResumeDocument content, String templateId, ResumeStyle style, UUID sourceSnapshotId,
                              String targetTitle, Provenance provenance, Instant generatedAt) {
        static VersionView of(VersionRow v) {
            return new VersionView(v.id(), v.resumeId(), v.versionNo(), v.origin(), v.parentVersionId(), v.content(),
                    v.templateId(), v.style(), v.sourceSnapshotId(), v.targetTitle(),
                    new Provenance(v.promptId(), v.promptVersion(), v.aiProvider(), v.aiModel()), v.generatedAt());
        }
    }

    public record Provenance(String promptId, String promptVersion, String aiProvider, String aiModel) {}

    /** Rendering (to fit the page budget) happens outside the transaction; only the inserts are transactional. */
    public GenerateResult generate(UUID userId, GenerateCommand cmd) {
        TemplateCatalog.get(cmd.templateId());
        if (cmd.aiPolish()) requireAi(userId, cmd.emailVerified());
        Snapshot snap = profiles.snapshot(userId, cmd.profileId());
        ResumeStyle style = (cmd.style() == null ? ResumeStyle.defaults() : cmd.style()).withDefaults();

        Fitted fitted = fit(snap.content(), cmd, style);
        Instant now = clock.instant();
        UUID resumeId = Ids.newId();
        String name = cmd.name() != null && !cmd.name().isBlank() ? cmd.name().strip()
                : cmd.targetTitle() != null ? "Résumé – " + cmd.targetTitle() : "Résumé";
        record Saved(VersionRow v, UUID jobId) {}
        Saved saved = tx.execute(st -> {
            repo.insertResume(new ResumeRow(resumeId, userId, name, cmd.targetTitle(), cmd.targetCompany(), null, now, now));
            VersionRow v = repo.insertVersion(userId, new VersionRow(Ids.newId(), resumeId, 0, null, "generated",
                    fitted.result().document(), cmd.templateId(), style, snap.id(), cmd.targetTitle(), null, null, null,
                    null, null, now), now);
            UUID jobId = cmd.aiPolish()
                    ? jobs.enqueue(userId, POLISH_JOB, POLISH_JOB + ":" + v.id(), Map.of("resumeId", resumeId.toString(),
                            "versionId", v.id().toString()))
                    : null;
            return new Saved(v, jobId);
        });
        return new GenerateResult(view(userId, resumeId), VersionView.of(saved.v()), fitted.result().warnings(),
                fitted.pages(), saved.jobId());
    }

    record Fitted(ResumeGenerator.Result result, int pages) {}

    /** Re-generates with progressively tighter limits until the PDF fits the requested length. */
    Fitted fit(Content profile, GenerateCommand cmd, ResumeStyle style) {
        int target = switch (cmd.length()) {
            case ONE_PAGE -> 1;
            case TWO_PAGE -> 2;
            case FULL -> Integer.MAX_VALUE;
        };
        ResumeGenerator.Result r = null;
        int pages = 0;
        for (int trim = 0; trim < MAX_FIT_ITERATIONS; trim++) {
            r = generator.generate(profile, new ResumeGenerator.Options(cmd.trackId(), cmd.length(), cmd.templateId(),
                    cmd.sectionOrder(), trim));
            pages = pdf.render(html.render(r.document(), cmd.templateId(), style), style.pdfFontFamily(), null).pageCount();
            if (pages <= target) return new Fitted(r, pages);
        }
        List<String> w = new ArrayList<>(r.warnings());
        w.add("The content does not fit on " + target + " page(s) even after shortening; it currently uses " + pages
                + ". Remove some content or choose a longer length.");
        return new Fitted(new ResumeGenerator.Result(r.document(), w), pages);
    }

    private void requireAi(UUID userId, boolean emailVerified) {
        if (!emailVerified) {
            throw new ApiException(org.springframework.http.HttpStatus.FORBIDDEN, "email-not-verified",
                    "E-mail not verified", "Verify your e-mail address before using AI features.");
        }
        var a = ai.availability(userId);
        if (!a.consentGiven()) throw AiException.consentRequired();
        if (!a.providerConfigured()) throw AiException.notConfigured();
    }

    public UUID requestPolish(UUID userId, boolean emailVerified, UUID resumeId, UUID versionId) {
        requireAi(userId, emailVerified);
        version(userId, resumeId, versionId);
        return jobs.enqueue(userId, POLISH_JOB, POLISH_JOB + ":" + versionId,
                Map.of("resumeId", resumeId.toString(), "versionId", versionId.toString()));
    }

    public List<ResumeView> list(UUID userId) {
        return repo.list(userId).stream().map(r -> toView(r, List.of())).toList();
    }

    public ResumeView view(UUID userId, UUID resumeId) {
        ResumeRow r = repo.find(userId, resumeId).orElseThrow(() -> ApiException.notFound("Résumé"));
        return toView(r, repo.versions(userId, resumeId).stream().map(v -> new VersionSummary(v.id(), v.versionNo(),
                v.origin(), v.templateId(), v.parentVersionId(), v.promptVersion(), v.aiModel(), v.generatedAt())).toList());
    }

    private static ResumeView toView(ResumeRow r, List<VersionSummary> versions) {
        return new ResumeView(r.id(), r.name(), r.targetTitle(), r.targetCompany(), r.currentVersionId(), r.createdAt(),
                r.updatedAt(), versions);
    }

    public VersionView version(UUID userId, UUID resumeId, UUID versionId) {
        return VersionView.of(versionRow(userId, resumeId, versionId));
    }

    VersionRow versionRow(UUID userId, UUID resumeId, UUID versionId) {
        return repo.findVersion(userId, resumeId, versionId).orElseThrow(() -> ApiException.notFound("Résumé version"));
    }

    public void rename(UUID userId, UUID resumeId, String name) {
        repo.find(userId, resumeId).orElseThrow(() -> ApiException.notFound("Résumé"));
        repo.rename(userId, resumeId, name.strip(), clock.instant());
    }

    public void delete(UUID userId, UUID resumeId) {
        if (!repo.delete(userId, resumeId)) throw ApiException.notFound("Résumé");
    }

    /**
     * Saves an edited document as a new version. Fact links are verified against the snapshot the parent was built
     * from; any bullet whose text differs from both its fact and the parent's text is marked {@code userAuthored}.
     */
    public VersionView saveEdited(UUID userId, UUID resumeId, UUID parentVersionId, ResumeDocument content,
                                  String templateId, ResumeStyle style) {
        TemplateCatalog.get(templateId);
        VersionRow parent = versionRow(userId, resumeId, parentVersionId);
        Map<UUID, String> factTexts = parent.sourceSnapshotId() == null ? Map.of()
                : factTexts(profiles.getSnapshot(userId, parent.sourceSnapshotId()).content());
        Map<List<UUID>, Set<String>> parentTexts = new HashMap<>();
        for (Section s : parent.content().sections()) {
            for (Item it : s.items()) {
                for (Bullet b : it.bullets()) {
                    if (!b.userAuthored()) parentTexts.computeIfAbsent(b.factIds(), k -> new HashSet<>()).add(b.text());
                }
            }
        }
        List<Section> sections = new ArrayList<>();
        for (Section s : content.sections()) {
            List<Item> items = new ArrayList<>();
            for (Item it : s.items()) {
                for (UUID f : it.factIds()) {
                    if (!factTexts.containsKey(f)) throw unknownFact();
                }
                List<Bullet> bullets = new ArrayList<>();
                for (Bullet b : it.bullets()) {
                    for (UUID f : b.factIds()) {
                        if (!factTexts.containsKey(f)) throw unknownFact();
                    }
                    String text = b.text().strip();
                    boolean verbatimFact = b.factIds().size() == 1 && text.equals(factTexts.get(b.factIds().get(0)));
                    boolean unchanged = parentTexts.getOrDefault(b.factIds(), Set.of()).contains(text);
                    boolean authored = b.factIds().isEmpty() || !(verbatimFact || unchanged);
                    bullets.add(new Bullet(text, b.factIds(), authored));
                }
                items.add(new Item(it.id() == null ? Ids.newId() : it.id(), it.title(), it.organization(), it.location(),
                        it.dates(), it.text(), bullets, it.factIds()));
            }
            sections.add(new Section(s.kind(), s.title(), items));
        }
        Instant now = clock.instant();
        VersionRow v = tx.execute(st -> repo.insertVersion(userId, new VersionRow(Ids.newId(), resumeId, 0, parentVersionId, "edited",
                new ResumeDocument(content.header(), sections), templateId,
                (style == null ? parent.style() : style).withDefaults(), parent.sourceSnapshotId(), parent.targetTitle(),
                parent.targetLevel(), null, null, null, null, now), now));
        return VersionView.of(v);
    }

    /** Called by the polish job with an already fact-guarded document. */
    VersionView savePolished(UUID userId, VersionRow parent, ResumeDocument content, com.careerforge.ai.AiOutcome.Meta meta) {
        Instant now = clock.instant();
        return tx.execute(st -> VersionView.of(repo.insertVersion(userId, new VersionRow(Ids.newId(), parent.resumeId(), 0, parent.id(),
                "generated", content, parent.templateId(), parent.style(), parent.sourceSnapshotId(), parent.targetTitle(),
                parent.targetLevel(), meta.promptId(), meta.promptVersion(), meta.provider(), meta.model(), now), now)));
    }

    private static ApiException unknownFact() {
        return ApiException.unprocessable("unknown-fact", "Unknown fact reference",
                "The résumé references a profile fact that does not exist in the profile it was generated from.");
    }

    static Map<UUID, String> factTexts(Content c) {
        Map<UUID, String> m = new HashMap<>();
        c.employments().forEach(e -> {
            m.put(e.id(), e.title() + " " + e.company());
            e.achievements().forEach(a -> m.put(a.id(), a.text()));
        });
        c.projects().forEach(p -> {
            m.put(p.id(), p.name());
            p.highlights().forEach(a -> m.put(a.id(), a.text()));
        });
        c.educations().forEach(e -> m.put(e.id(), e.institution()));
        c.certifications().forEach(e -> m.put(e.id(), e.name()));
        return m;
    }

    // ---- rendering ----------------------------------------------------------------------------------------------

    public String previewHtml(ResumeDocument doc, String templateId, ResumeStyle style) {
        return html.render(doc, templateId, (style == null ? ResumeStyle.defaults() : style).withDefaults());
    }

    public String previewHtml(UUID userId, UUID resumeId, UUID versionId) {
        VersionRow v = versionRow(userId, resumeId, versionId);
        return html.render(v.content(), v.templateId(), v.style().withDefaults());
    }

    public record Export(byte[] bytes, String filename, String contentType, Integer pageCount) {}

    public Export export(UUID userId, UUID resumeId, UUID versionId, String format) {
        VersionRow v = versionRow(userId, resumeId, versionId);
        ResumeStyle style = v.style().withDefaults();
        String base = fileBase(v.content().header().fullName());
        return switch (format) {
            case "pdf" -> {
                String title = v.content().header().fullName() == null ? "Résumé" : v.content().header().fullName() + " – Résumé";
                var r = pdf.render(html.render(v.content(), v.templateId(), style), style.pdfFontFamily(), title);
                yield new Export(r.bytes(), base + ".pdf", "application/pdf", r.pageCount());
            }
            case "docx" -> new Export(docx.render(v.content(), v.templateId(), style), base + ".docx",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document", null);
            default -> throw ApiException.badRequest("unsupported-format", "Supported formats: pdf, docx.");
        };
    }

    static String fileBase(String fullName) {
        String n = fullName == null ? "" : fullName.replaceAll("[^\\p{L}\\p{N} _-]", "").strip().replaceAll("\\s+", "_");
        return (n.isEmpty() ? "Resume" : n + "_Resume");
    }

    @Override
    public String section() {
        return "resumes";
    }

    @Override
    public Object exportFor(UUID userId) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ResumeRow r : repo.list(userId)) {
            out.add(Map.of("resume", r, "versions", repo.versions(userId, r.id()).stream().map(VersionView::of).toList()));
        }
        return out;
    }
}
