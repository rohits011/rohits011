package com.careerforge.documents;

import com.careerforge.documents.ImportService.ApplyMode;
import com.careerforge.documents.ImportService.ApplyResult;
import com.careerforge.documents.ImportService.ImportSummary;
import com.careerforge.documents.ImportService.ImportView;
import com.careerforge.profile.ProfileModel.Content;
import com.careerforge.shared.security.CurrentUser;
import com.careerforge.shared.web.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/imports")
class ImportController {
    private final ImportService imports;

    ImportController(ImportService imports) {
        this.imports = imports;
    }

    @PostMapping(path = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<ImportView> importResume(CurrentUser user, @RequestParam("file") MultipartFile file,
                                            @RequestParam(name = "ai", defaultValue = "false") boolean ai) throws IOException {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("empty-file", "The uploaded file is empty.");
        ImportView v = imports.importResume(user.id(), user.emailVerified(), file.getBytes(), file.getOriginalFilename(), ai);
        return ResponseEntity.status(v.jobId() == null ? HttpStatus.CREATED : HttpStatus.ACCEPTED)
                .location(URI.create("/api/v1/imports/" + v.id())).body(v);
    }

    @GetMapping
    List<ImportSummary> list(CurrentUser user) {
        return imports.list(user.id());
    }

    @GetMapping("/{id}")
    ImportView get(CurrentUser user, @PathVariable UUID id) {
        return imports.view(user.id(), id);
    }

    @PostMapping("/{id}/ai-extraction")
    ResponseEntity<Map<String, UUID>> aiExtraction(CurrentUser user, @PathVariable UUID id) {
        UUID jobId = imports.requestAiExtraction(user.id(), user.emailVerified(), id);
        return ResponseEntity.accepted().body(Map.of("jobId", jobId));
    }

    record ApplyRequest(@NotNull ApplyMode mode, UUID profileId, Integer expectedVersion, @Valid Content content) {}

    @PostMapping("/{id}/apply")
    ApplyResult apply(CurrentUser user, @PathVariable UUID id, @Valid @RequestBody ApplyRequest req) {
        return imports.apply(user.id(), id, req.mode(), req.profileId(), req.content(), req.expectedVersion());
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(CurrentUser user, @PathVariable UUID id) {
        imports.delete(user.id(), id);
        return ResponseEntity.noContent().build();
    }
}
