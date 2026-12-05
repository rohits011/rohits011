package com.careerforge.documents;

import com.careerforge.ai.AiOutcome;
import com.careerforge.ai.AiTask;
import com.careerforge.ai.AiTaskRunner;
import com.careerforge.documents.UploadRepository.Upload;
import com.careerforge.documents.parse.AiResumeExtraction;
import com.careerforge.documents.parse.GroundedExtractionMapper;
import com.careerforge.jobs.JobHandler;
import com.careerforge.shared.web.ApiException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Background AI extraction of an uploaded résumé. The result replaces the deterministic draft only if it succeeds. */
@Component
class ResumeExtractJobHandler implements JobHandler {
    private final UploadRepository uploads;
    private final AiTaskRunner ai;
    private final JsonMapper mapper;

    ResumeExtractJobHandler(UploadRepository uploads, AiTaskRunner ai, JsonMapper mapper) {
        this.uploads = uploads;
        this.ai = ai;
        this.mapper = mapper;
    }

    @Override
    public String type() {
        return ImportService.AI_JOB_TYPE;
    }

    @Override
    public JsonNode handle(UUID jobId, UUID userId, JsonNode payload, Progress progress) {
        UUID uploadId = UUID.fromString(payload.path("uploadId").asString());
        Upload upload = uploads.find(userId, uploadId).orElseThrow(() -> ApiException.notFound("Import"));
        String text = upload.extractedText() == null ? "" : upload.extractedText();
        if (text.isBlank()) {
            throw ApiException.unprocessable("no-text", "No text", "The document contains no extractable text.");
        }
        progress.report(10);
        AiOutcome<AiResumeExtraction> outcome = ai.run(AiTask.of(userId, "resume-extract",
                Map.of("resume_text", text), AiResumeExtraction.class, upload.sha256(), Duration.ofDays(7)));
        progress.report(80);
        GroundedExtractionMapper.Result mapped = new GroundedExtractionMapper(text).map(outcome.result());

        List<String> warnings = new ArrayList<>(upload.warnings().stream()
                .filter(w -> !w.startsWith("AI:")).toList());
        mapped.warnings().forEach(w -> warnings.add("AI: " + w));
        uploads.updateDraft(userId, uploadId, mapped.content(), "ai", warnings);

        var result = mapper.createObjectNode();
        result.put("uploadId", uploadId.toString());
        result.put("droppedItems", mapped.droppedItems());
        result.put("droppedFields", mapped.droppedFields());
        result.set("warnings", mapper.valueToTree(mapped.warnings()));
        result.set("ai", mapper.valueToTree(outcome.meta()));
        return result;
    }
}
