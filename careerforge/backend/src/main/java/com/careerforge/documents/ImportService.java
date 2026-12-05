package com.careerforge.documents;

import com.careerforge.ai.AiTaskRunner;
import com.careerforge.documents.UploadRepository.NewUpload;
import com.careerforge.documents.UploadRepository.Upload;
import com.careerforge.documents.parse.ResumeTextParser;
import com.careerforge.identity.UserAccountService;
import com.careerforge.jobs.JobService;
import com.careerforge.profile.ProfileMerger;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.profile.ProfileRepository.StoredProfile;
import com.careerforge.profile.ProfileService;
import com.careerforge.shared.AccountDataContributor;
import com.careerforge.shared.Ids;
import com.careerforge.shared.config.CareerForgeProperties;
import com.careerforge.shared.web.ApiException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Résumé import: extract text safely, parse deterministically into a draft, optionally queue an AI extraction that
 * replaces the draft with a grounded one, and finally apply the reviewed draft to a profile (create or merge).
 */
@Service
public class ImportService implements AccountDataContributor {
    private static final Logger log = LoggerFactory.getLogger(ImportService.class);
    public static final String AI_JOB_TYPE = "resume-extract";
    static final Duration UPLOAD_TTL = Duration.ofDays(30);

    private final DocumentExtractor extractor;
    private final ResumeTextParser parser;
    private final UploadRepository uploads;
    private final ProfileService profiles;
    private final UserAccountService accounts;
    private final JobService jobs;
    private final AiTaskRunner ai;
    private final CareerForgeProperties props;
    private final Clock clock;

    public ImportService(DocumentExtractor extractor, ResumeTextParser parser, UploadRepository uploads,
                         ProfileService profiles, UserAccountService accounts, JobService jobs, AiTaskRunner ai,
                         CareerForgeProperties props, Clock clock) {
        this.extractor = extractor;
        this.parser = parser;
        this.uploads = uploads;
        this.profiles = profiles;
        this.accounts = accounts;
        this.jobs = jobs;
        this.ai = ai;
        this.props = props;
        this.clock = clock;
    }

    public record ImportView(UUID id, String filename, String mimeType, int sizeBytes, Integer pageCount,
                             String extractedText, List<String> warnings, Content draft, String draftSource,
                             boolean rawStored, Instant appliedAt, Instant createdAt, UUID jobId) {
        static ImportView of(Upload u, UUID jobId) {
            return new ImportView(u.id(), u.filename(), u.mimeType(), u.sizeBytes(), u.pageCount(), u.extractedText(),
                    u.warnings(), u.draft(), u.draftSource(), u.rawStored(), u.appliedAt(), u.createdAt(), jobId);
        }
    }

    public record ImportSummary(UUID id, String filename, String draftSource, Instant appliedAt, Instant createdAt) {}

    public ImportView importResume(UUID userId, boolean emailVerified, byte[] bytes, String filename, boolean useAi) {
        if (useAi) requireAiReady(userId, emailVerified); // fail fast, before storing anything
        DocumentKind kind = extractor.detect(bytes, filename);
        ExtractedText extracted = extractor.extract(bytes, filename, props.limits().maxResumePages());
        TextSanitizer.Result clean = TextSanitizer.sanitize(extracted.text());
        String text = clean.text();
        List<String> warnings = new ArrayList<>(extracted.warnings());
        warnings.addAll(clean.warnings());
        if (text.length() > props.limits().maxTextChars()) {
            text = text.substring(0, props.limits().maxTextChars());
            warnings.add("The document text was truncated to " + props.limits().maxTextChars() + " characters.");
        }
        Instant now = clock.instant();
        ResumeTextParser.ParseResult parsed = parser.parse(text, YearMonth.now(clock));
        warnings.addAll(parsed.warnings());

        int retentionDays = accounts.settings(userId).rawUploadRetentionDays();
        UUID id = Ids.newId();
        uploads.insert(new NewUpload(id, userId, "resume_import", safeFilename(filename), kind.mimeType, bytes.length,
                sha256(bytes), extracted.pageCount(), text, warnings, parsed.content(),
                retentionDays > 0 ? bytes : null, retentionDays > 0 ? now.plus(Duration.ofDays(retentionDays)) : null, now));

        UUID jobId = useAi ? jobs.enqueue(userId, AI_JOB_TYPE, AI_JOB_TYPE + ":" + id, Map.of("uploadId", id.toString())) : null;
        return ImportView.of(uploads.find(userId, id).orElseThrow(), jobId);
    }

    /** Queues (or re-queues) AI extraction for an existing upload. */
    public UUID requestAiExtraction(UUID userId, boolean emailVerified, UUID uploadId) {
        requireAiReady(userId, emailVerified);
        get(userId, uploadId);
        return jobs.enqueue(userId, AI_JOB_TYPE, AI_JOB_TYPE + ":" + uploadId, Map.of("uploadId", uploadId.toString()));
    }

    private void requireAiReady(UUID userId, boolean emailVerified) {
        if (!emailVerified) {
            throw new ApiException(org.springframework.http.HttpStatus.FORBIDDEN, "email-not-verified",
                    "E-mail not verified", "Verify your e-mail address before using AI features.");
        }
        var a = ai.availability(userId);
        if (!a.consentGiven()) throw com.careerforge.ai.AiException.consentRequired();
        if (!a.providerConfigured()) throw com.careerforge.ai.AiException.notConfigured();
    }

    public ImportView view(UUID userId, UUID id) {
        return ImportView.of(get(userId, id), null);
    }

    public List<ImportSummary> list(UUID userId) {
        return uploads.list(userId, 50).stream()
                .map(u -> new ImportSummary(u.id(), u.filename(), u.draftSource(), u.appliedAt(), u.createdAt())).toList();
    }

    public void delete(UUID userId, UUID id) {
        if (!uploads.delete(userId, id)) throw ApiException.notFound("Import");
    }

    public enum ApplyMode {
        @com.fasterxml.jackson.annotation.JsonProperty("create") CREATE,
        @com.fasterxml.jackson.annotation.JsonProperty("merge") MERGE
    }

    public record ApplyResult(UUID profileId, int profileVersion, int itemsAdded, int duplicatesSkipped) {}

    /**
     * Applies a reviewed draft. {@code content} is the user's edited version of the draft (the UI sends it back);
     * when null the stored draft is used as is.
     */
    @Transactional
    public ApplyResult apply(UUID userId, UUID uploadId, ApplyMode mode, UUID profileId, Content content,
                             Integer expectedVersion) {
        Upload u = get(userId, uploadId);
        Content draft = content != null ? content : u.draft();
        if (draft == null) throw ApiException.unprocessable("no-draft", "Nothing to apply", "This import has no draft.");
        StoredProfile result;
        int added, skipped;
        if (mode == ApplyMode.CREATE) {
            boolean hasMaster = profiles.list(userId).stream().anyMatch(StoredProfile::master);
            result = profiles.create(userId, hasMaster ? "Imported profile" : "Master profile", !hasMaster, draft);
            added = countItems(draft);
            skipped = 0;
        } else {
            if (profileId == null) throw ApiException.badRequest("profile-required", "profileId is required for merge.");
            StoredProfile target = profiles.get(userId, profileId);
            ProfileMerger.Result merged = ProfileMerger.merge(target.content(), draft);
            result = profiles.replace(userId, profileId, target.name(), merged.content(),
                    expectedVersion != null ? expectedVersion : target.version());
            added = merged.added();
            skipped = merged.skippedDuplicates();
        }
        uploads.markApplied(userId, uploadId, clock.instant());
        return new ApplyResult(result.id(), result.version(), added, skipped);
    }

    Upload get(UUID userId, UUID id) {
        return uploads.find(userId, id).orElseThrow(() -> ApiException.notFound("Import"));
    }

    @Scheduled(fixedDelayString = "PT1H", initialDelayString = "PT2M")
    public void purge() {
        Instant now = clock.instant();
        int raw = uploads.purgeRawBytes(now);
        int old = uploads.purgeOlderThan(now.minus(UPLOAD_TTL));
        if (raw + old > 0) log.info("Upload retention: cleared {} original file(s), deleted {} expired import(s)", raw, old);
    }

    @Override
    public String section() {
        return "imports";
    }

    @Override
    public Object exportFor(UUID userId) {
        return uploads.list(userId, 1000).stream().map(u -> ImportView.of(u, null)).toList();
    }

    private static int countItems(Content c) {
        return c.employments().size() + c.educations().size() + c.skills().size() + c.certifications().size()
                + c.projects().size() + c.links().size();
    }

    static String safeFilename(String name) {
        if (name == null) return null;
        String base = name.replaceAll(".*[/\\\\]", "").replaceAll("[\\p{Cntrl}]", "");
        return base.length() > 200 ? base.substring(0, 200) : base;
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
