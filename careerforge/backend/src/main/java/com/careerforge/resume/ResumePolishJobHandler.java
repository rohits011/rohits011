package com.careerforge.resume;

import com.careerforge.ai.AiOutcome;
import com.careerforge.ai.AiTask;
import com.careerforge.ai.AiTaskRunner;
import com.careerforge.jobs.JobHandler;
import com.careerforge.profile.ProfileService;
import com.careerforge.resume.ResumeDocument.Bullet;
import com.careerforge.resume.ResumeDocument.Item;
import com.careerforge.resume.ResumeDocument.Section;
import com.careerforge.resume.ResumeRepository.VersionRow;
import com.careerforge.shared.web.ApiException;
import java.time.Clock;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * AI wording pass over a generated résumé. Every rewritten line goes through {@link FactGuard}; violations are sent
 * back for regeneration, and any line that still fails keeps the user's original fact text verbatim.
 */
@Component
class ResumePolishJobHandler implements JobHandler {
    private final ResumeService resumes;
    private final ProfileService profiles;
    private final AiTaskRunner ai;
    private final FactGuard guard;
    private final JsonMapper mapper;
    private final Clock clock;

    ResumePolishJobHandler(ResumeService resumes, ProfileService profiles, AiTaskRunner ai, FactGuard guard,
                           JsonMapper mapper, Clock clock) {
        this.resumes = resumes;
        this.profiles = profiles;
        this.ai = ai;
        this.guard = guard;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public String type() {
        return ResumeService.POLISH_JOB;
    }

    @Override
    public JsonNode handle(UUID jobId, UUID userId, JsonNode payload, Progress progress) {
        UUID resumeId = UUID.fromString(payload.path("resumeId").asString());
        UUID versionId = UUID.fromString(payload.path("versionId").asString());
        VersionRow source = resumes.versionRow(userId, resumeId, versionId);
        if (source.sourceSnapshotId() == null) {
            throw ApiException.unprocessable("no-snapshot", "Cannot polish", "This version is not linked to a profile.");
        }
        var profile = profiles.getSnapshot(userId, source.sourceSnapshotId()).content();
        FactCatalog catalog = new FactCatalog(profile, source.content(), YearMonth.now(clock));
        if (catalog.bulletFacts().isEmpty()) {
            throw ApiException.unprocessable("nothing-to-polish", "Nothing to polish",
                    "This résumé has no profile-linked bullet points to rewrite.");
        }
        progress.report(10);

        String target = source.targetTitle() == null ? "not specified" : source.targetTitle();
        var task = AiTask.of(userId, "resume-polish", Map.of("target_title", target,
                        "context_facts", catalog.renderContext(), "bullet_facts", catalog.renderBullets()),
                PolishResult.class, PromptFingerprint.of(target, catalog.renderContext(), catalog.renderBullets()),
                java.time.Duration.ofDays(7))
                .withPostCheck(r -> violations(r, catalog))
                .acceptingUnresolved();
        AiOutcome<PolishResult> outcome = ai.run(task);
        progress.report(80);

        // apply only lines that pass the guard; everything else keeps the original fact text
        Map<UUID, String> rewritten = new HashMap<>();
        List<String> rejected = new ArrayList<>();
        for (PolishResult.Bullet b : outcome.result().bullets()) {
            CheckedLine c = checkBullet(b, catalog);
            if (c.violations().isEmpty()) rewritten.put(c.factId(), b.text().strip());
            else rejected.add(c.label() + ": " + String.join("; ", c.violations()));
        }
        String summary = null;
        List<UUID> summaryFacts = List.of();
        if (outcome.result().summary() != null) {
            List<String> sv = checkSummary(outcome.result().summary(), catalog);
            if (sv.isEmpty()) {
                summary = outcome.result().summary().text().strip();
                summaryFacts = outcome.result().summary().factIds().stream().map(catalog::get)
                        .filter(f -> f != null && f.factId() != null).map(FactCatalog.Fact::factId).distinct().toList();
            } else {
                rejected.add("summary: " + String.join("; ", sv));
            }
        }

        ResumeDocument polished = apply(source.content(), rewritten, summary, summaryFacts);
        var saved = resumes.savePolished(userId, source, polished, outcome.meta());

        var result = mapper.createObjectNode();
        result.put("resumeId", resumeId.toString());
        result.put("versionId", saved.id().toString());
        // count only lines whose wording actually changed; an accepted but identical line is not a rewrite
        Map<UUID, String> originals = new HashMap<>();
        catalog.bulletFacts().forEach(f -> originals.put(f.factId(), f.text().strip()));
        long changed = rewritten.entrySet().stream().filter(e -> !e.getValue().equals(originals.get(e.getKey()))).count();
        result.put("bulletsRewritten", changed);
        result.put("bulletsKeptOriginal", catalog.bulletFacts().size() - changed);
        result.put("summaryWritten", summary != null);
        result.set("rejected", mapper.valueToTree(rejected));
        result.set("ai", mapper.valueToTree(outcome.meta()));
        return result;
    }

    record CheckedLine(UUID factId, String label, List<String> violations) {}

    CheckedLine checkBullet(PolishResult.Bullet b, FactCatalog catalog) {
        List<String> v = new ArrayList<>();
        List<FactGuard.FactContext> cited = new ArrayList<>();
        UUID primary = null;
        String label = String.join(",", b.factIds());
        for (String alias : b.factIds()) {
            FactCatalog.Fact f = catalog.get(alias);
            if (f == null) {
                v.add("unknown fact id " + alias);
                continue;
            }
            cited.add(f.context());
            if (primary == null && catalog.bulletFacts().contains(f)) primary = f.factId();
        }
        if (primary == null) v.add("does not cite one of the bullet facts it should rewrite");
        if (v.isEmpty()) v.addAll(guard.check(b.text(), cited, null).violations());
        return new CheckedLine(primary, label, v);
    }

    List<String> checkSummary(PolishResult.Summary s, FactCatalog catalog) {
        List<FactGuard.FactContext> cited = new ArrayList<>();
        List<String> v = new ArrayList<>();
        for (String alias : s.factIds()) {
            FactCatalog.Fact f = catalog.get(alias);
            if (f == null) v.add("unknown fact id " + alias);
            else cited.add(f.context());
        }
        if (!v.isEmpty()) return v;
        return guard.check(s.text(), cited, "Skills: " + catalog.skillsLine()).violations();
    }

    /** Messages fed back to the model for a regeneration attempt. */
    List<String> violations(PolishResult r, FactCatalog catalog) {
        List<String> out = new ArrayList<>();
        Set<UUID> covered = new LinkedHashSet<>();
        for (PolishResult.Bullet b : r.bullets()) {
            CheckedLine c = checkBullet(b, catalog);
            if (c.factId() != null) covered.add(c.factId());
            for (String v : c.violations()) out.add("bullet citing " + c.label() + ": " + v + ". Use only what the cited fact says.");
        }
        for (FactCatalog.Fact f : catalog.bulletFacts()) {
            if (!covered.contains(f.factId())) out.add("missing rewrite for " + f.alias());
        }
        if (r.summary() != null) {
            for (String v : checkSummary(r.summary(), catalog)) out.add("summary: " + v + ". Remove it or cite the fact that states it.");
        }
        return out;
    }

    static ResumeDocument apply(ResumeDocument doc, Map<UUID, String> rewritten, String summary, List<UUID> summaryFacts) {
        List<Section> sections = new ArrayList<>();
        boolean summaryPlaced = false;
        for (Section s : doc.sections()) {
            if (s.kind().equals("summary")) {
                if (summary != null) {
                    sections.add(new Section("summary", s.title(), List.of(new Item(
                            s.items().isEmpty() ? com.careerforge.shared.Ids.newId() : s.items().get(0).id(),
                            null, null, null, null, summary, List.of(), summaryFacts))));
                    summaryPlaced = true;
                } else {
                    sections.add(s);
                }
                continue;
            }
            List<Item> items = new ArrayList<>();
            for (Item it : s.items()) {
                List<Bullet> bullets = new ArrayList<>();
                for (Bullet b : it.bullets()) {
                    String t = !b.userAuthored() && b.factIds().size() == 1 ? rewritten.get(b.factIds().get(0)) : null;
                    bullets.add(t == null ? b : new Bullet(t, b.factIds(), false));
                }
                items.add(new Item(it.id(), it.title(), it.organization(), it.location(), it.dates(), it.text(), bullets, it.factIds()));
            }
            sections.add(new Section(s.kind(), s.title(), items));
        }
        if (summary != null && !summaryPlaced) {
            sections.add(0, new Section("summary", "Summary", List.of(new Item(com.careerforge.shared.Ids.newId(), null, null,
                    null, null, summary, List.of(), summaryFacts))));
        }
        return new ResumeDocument(doc.header(), sections);
    }

    static final class PromptFingerprint {
        static String of(String... parts) {
            try {
                var md = java.security.MessageDigest.getInstance("SHA-256");
                for (String p : parts) md.update((p + "\u0000").getBytes(java.nio.charset.StandardCharsets.UTF_8));
                return java.util.HexFormat.of().formatHex(md.digest());
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
