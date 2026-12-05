package com.careerforge.resume;

import com.careerforge.resume.ResumeService.GenerateCommand;
import com.careerforge.resume.ResumeService.GenerateResult;
import com.careerforge.resume.ResumeService.ResumeView;
import com.careerforge.resume.ResumeService.VersionView;
import com.careerforge.shared.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
class ResumeController {
    /** Previews are sandboxed: no scripts, no external loads, no framing by other sites. */
    static final String PREVIEW_CSP = "default-src 'none'; style-src 'unsafe-inline'; img-src data:; frame-ancestors 'self'";
    private final ResumeService resumes;

    ResumeController(ResumeService resumes) {
        this.resumes = resumes;
    }

    @GetMapping("/templates")
    Map<String, Object> templates() {
        return Map.of("templates", TemplateCatalog.ALL, "styleDefaults", ResumeStyle.defaults(),
                "styleOptions", Map.of("font", List.of("sans", "serif", "carlito"), "fontSizePt", Map.of("min", 9.0, "max", 12.0),
                        "spacing", List.of("compact", "normal", "relaxed"), "pageSize", List.of("a4", "letter")),
                "sections", List.of("summary", "experience", "skills", "projects", "education", "certifications"));
    }

    record GenerateRequest(@NotNull UUID profileId, UUID trackId, @Size(max = 120) String name,
                           @Size(max = 120) String targetTitle, @Size(max = 120) String targetCompany,
                           ResumeGenerator.Length length, @Pattern(regexp = "classic|modern|senior") String templateId,
                           @Valid ResumeStyle style,
                           @Size(max = 8) List<@Pattern(regexp = "summary|experience|education|skills|projects|certifications") String> sectionOrder,
                           Boolean ai) {}

    @PostMapping("/resumes/generate")
    ResponseEntity<GenerateResult> generate(CurrentUser user, @Valid @RequestBody GenerateRequest req) {
        GenerateResult r = resumes.generate(user.id(), new GenerateCommand(req.profileId(), req.trackId(), req.name(),
                req.targetTitle(), req.targetCompany(), req.length() == null ? ResumeGenerator.Length.ONE_PAGE : req.length(),
                req.templateId() == null ? "classic" : req.templateId(), req.style(), req.sectionOrder(),
                Boolean.TRUE.equals(req.ai()), user.emailVerified()));
        return ResponseEntity.status(r.jobId() == null ? HttpStatus.CREATED : HttpStatus.ACCEPTED)
                .location(URI.create("/api/v1/resumes/" + r.resume().id())).body(r);
    }

    @GetMapping("/resumes")
    List<ResumeView> list(CurrentUser user) {
        return resumes.list(user.id());
    }

    @GetMapping("/resumes/{id}")
    ResumeView get(CurrentUser user, @PathVariable UUID id) {
        return resumes.view(user.id(), id);
    }

    record RenameRequest(@NotBlank @Size(max = 120) String name) {}

    @PatchMapping("/resumes/{id}")
    ResumeView rename(CurrentUser user, @PathVariable UUID id, @Valid @RequestBody RenameRequest req) {
        resumes.rename(user.id(), id, req.name());
        return resumes.view(user.id(), id);
    }

    @DeleteMapping("/resumes/{id}")
    ResponseEntity<Void> delete(CurrentUser user, @PathVariable UUID id) {
        resumes.delete(user.id(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resumes/{id}/versions/{vid}")
    VersionView version(CurrentUser user, @PathVariable UUID id, @PathVariable UUID vid) {
        return resumes.version(user.id(), id, vid);
    }

    record SaveVersionRequest(@NotNull UUID parentVersionId, @Valid @NotNull ResumeDocument content,
                              @Pattern(regexp = "classic|modern|senior") String templateId, @Valid ResumeStyle style) {}

    @PostMapping("/resumes/{id}/versions")
    ResponseEntity<VersionView> save(CurrentUser user, @PathVariable UUID id, @Valid @RequestBody SaveVersionRequest req) {
        String template = req.templateId() != null ? req.templateId()
                : resumes.version(user.id(), id, req.parentVersionId()).templateId();
        VersionView v = resumes.saveEdited(user.id(), id, req.parentVersionId(), req.content(), template, req.style());
        return ResponseEntity.created(URI.create("/api/v1/resumes/" + id + "/versions/" + v.id())).body(v);
    }

    @PostMapping("/resumes/{id}/versions/{vid}/polish")
    ResponseEntity<Map<String, UUID>> polish(CurrentUser user, @PathVariable UUID id, @PathVariable UUID vid) {
        return ResponseEntity.accepted().body(Map.of("jobId", resumes.requestPolish(user.id(), user.emailVerified(), id, vid)));
    }

    @GetMapping(path = "/resumes/{id}/versions/{vid}/preview", produces = MediaType.TEXT_HTML_VALUE)
    ResponseEntity<String> preview(CurrentUser user, @PathVariable UUID id, @PathVariable UUID vid) {
        return html(resumes.previewHtml(user.id(), id, vid));
    }

    record PreviewRequest(@Valid @NotNull ResumeDocument content, @Pattern(regexp = "classic|modern|senior") String templateId,
                          @Valid ResumeStyle style) {}

    /** Live preview of unsaved edits in the studio. Renders HTML only (cheap); nothing is stored. */
    @PostMapping(path = "/resumes/preview", produces = MediaType.TEXT_HTML_VALUE)
    ResponseEntity<String> previewUnsaved(CurrentUser user, @Valid @RequestBody PreviewRequest req) {
        return html(resumes.previewHtml(req.content(), req.templateId() == null ? "classic" : req.templateId(), req.style()));
    }

    @GetMapping("/resumes/{id}/versions/{vid}/export")
    ResponseEntity<byte[]> export(CurrentUser user, @PathVariable UUID id, @PathVariable UUID vid,
                                  @RequestParam(defaultValue = "pdf") String format) {
        ResumeService.Export e = resumes.export(user.id(), id, vid, format);
        var headers = ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(e.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(e.filename(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "no-store");
        if (e.pageCount() != null) headers.header("X-Page-Count", String.valueOf(e.pageCount()));
        return headers.body(e.bytes());
    }

    private static ResponseEntity<String> html(String body) {
        return ResponseEntity.ok().contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
                .header("Content-Security-Policy", PREVIEW_CSP)
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(body);
    }
}
