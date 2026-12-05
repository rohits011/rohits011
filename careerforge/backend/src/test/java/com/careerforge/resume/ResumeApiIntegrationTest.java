package com.careerforge.resume;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.careerforge.documents.DocumentKind;
import com.careerforge.documents.Fixtures;
import com.careerforge.jobs.JobWorker;
import com.careerforge.support.Api;
import com.careerforge.support.IntegrationTest;
import com.careerforge.support.StubAiServer;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@IntegrationTest
class ResumeApiIntegrationTest {
    static StubAiServer stub;
    @Autowired MockMvc mvc;
    @Autowired JsonMapper mapper;
    @Autowired JobWorker worker;

    @BeforeAll
    static void start() throws Exception {
        stub = new StubAiServer();
    }

    @AfterAll
    static void stop() {
        stub.close();
    }

    @BeforeEach
    void reset() {
        stub.reset();
        worker.drain();
    }

    JsonNode json(ResultActions r) throws Exception {
        return mapper.readTree(r.andReturn().getResponse().getContentAsString());
    }

    /** Imports the sample résumé and applies it as the master profile; returns the profile id. */
    String profile(String uid) throws Exception {
        var file = new MockMultipartFile("file", "cv.docx", DocumentKind.DOCX.mimeType, Fixtures.docx(Fixtures.RESUME));
        String importId = json(mvc.perform(Api.auth(MockMvcRequestBuilders.multipart("/api/v1/imports/resume").file(file), uid))
                .andExpect(status().isCreated())).get("id").asString();
        return json(mvc.perform(Api.post(uid, "/api/v1/imports/{id}/apply", "{\"mode\":\"create\"}", importId))
                .andExpect(status().isOk())).get("profileId").asString();
    }

    JsonNode generate(String uid, String profileId, String extra) throws Exception {
        return json(mvc.perform(Api.post(uid, "/api/v1/resumes/generate",
                "{\"profileId\":\"" + profileId + "\",\"targetTitle\":\"Staff Engineer\"" + extra + "}")));
    }

    @Test
    void generatePreviewAndExport() throws Exception {
        String uid = Api.uid();
        String profileId = profile(uid);
        JsonNode g = generate(uid, profileId, ",\"length\":\"one_page\",\"templateId\":\"modern\"");
        assertThat(g.get("pageCount").asInt()).isEqualTo(1);
        assertThat(g.at("/version/versionNo").asInt()).isEqualTo(1);
        assertThat(g.at("/version/origin").asString()).isEqualTo("generated");
        assertThat(g.at("/version/sourceSnapshotId").asString()).isNotBlank();
        assertThat(g.get("warnings").toString()).contains("not yet confirmed"); // imported facts are unconfirmed
        String rid = g.at("/resume/id").asString(), vid = g.at("/version/id").asString();

        var preview = mvc.perform(Api.get(uid, "/api/v1/resumes/{id}/versions/{v}/preview", rid, vid))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", org.hamcrest.Matchers.containsString("default-src 'none'")))
                .andReturn().getResponse();
        assertThat(preview.getContentAsString()).contains("Priya Sharma").contains("Finly Payments");

        var pdf = mvc.perform(Api.get(uid, "/api/v1/resumes/{id}/versions/{v}/export?format=pdf", rid, vid))
                .andExpect(status().isOk()).andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("X-Page-Count", "1"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("Priya_Sharma_Resume.pdf")))
                .andReturn().getResponse().getContentAsByteArray();
        try (var d = Loader.loadPDF(pdf)) {
            assertThat(new PDFTextStripper().getText(d)).contains("Reduced p95 API latency from 800ms to 200ms");
            assertThat(d.getDocumentInformation().getTitle()).isEqualTo("Priya Sharma – Résumé");
        }
        var docx = mvc.perform(Api.get(uid, "/api/v1/resumes/{id}/versions/{v}/export?format=docx", rid, vid))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (var x = new XWPFDocument(new ByteArrayInputStream(docx)); var ex = new XWPFWordExtractor(x)) {
            assertThat(ex.getText()).contains("Finly Payments");
        }
        mvc.perform(Api.get(uid, "/api/v1/resumes/{id}/versions/{v}/export?format=rtf", rid, vid)).andExpect(status().isBadRequest());
        mvc.perform(Api.get(uid, "/api/v1/resumes")).andExpect(jsonPath("$[0].id").value(rid));
        mvc.perform(Api.get(uid, "/api/v1/templates")).andExpect(jsonPath("$.templates.length()").value(3));
    }

    @Test
    void longProfilesAreTrimmedToOnePage() throws Exception {
        String uid = Api.uid();
        StringBuilder jobs = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            if (i > 0) jobs.append(',');
            jobs.append("{\"company\":\"Company ").append(i).append("\",\"title\":\"Engineer\",\"start\":\"")
                    .append(2024 - 2 * i).append("-01\",\"end\":\"").append(2025 - 2 * i).append("-12\",\"achievements\":[");
            for (int b = 0; b < 8; b++) {
                if (b > 0) jobs.append(',');
                jobs.append("{\"text\":\"Delivered improvement number ").append(b)
                        .append(" for the platform team, covering reliability, observability and developer experience work\"}");
            }
            jobs.append("]}");
        }
        String profileId = json(mvc.perform(Api.post(uid, "/api/v1/profiles",
                "{\"content\":{\"contact\":{\"fullName\":\"Long Career\",\"email\":\"l@example.test\"},\"employments\":[" + jobs + "]}}"))
                .andExpect(status().isCreated())).get("id").asString();
        JsonNode g = generate(uid, profileId, ",\"length\":\"one_page\"");
        assertThat(g.get("pageCount").asInt()).isEqualTo(1);
        assertThat(g.get("warnings").toString()).contains("older role(s) were left out");
        JsonNode full = generate(uid, profileId, ",\"length\":\"full\"");
        assertThat(full.get("pageCount").asInt()).isGreaterThan(1);
    }

    @Test
    void editedVersionsTrackUserAuthoredTextAndRejectUnknownFacts() throws Exception {
        String uid = Api.uid();
        JsonNode g = generate(uid, profile(uid), "");
        String rid = g.at("/resume/id").asString(), vid = g.at("/version/id").asString();
        ObjectNode content = (ObjectNode) g.at("/version/content");
        ArrayNode bullets = (ArrayNode) content.at("/sections").valueStream()
                .filter(s -> s.get("kind").asString().equals("experience")).findFirst().orElseThrow().at("/items/0/bullets");
        ((ObjectNode) bullets.get(0)).put("text", "My own wording of the first bullet");
        String body = mapper.writeValueAsString(Map.of("parentVersionId", vid, "content", content));
        JsonNode v2 = json(mvc.perform(Api.post(uid, "/api/v1/resumes/{id}/versions", body, rid)).andExpect(status().isCreated()));
        assertThat(v2.get("versionNo").asInt()).isEqualTo(2);
        assertThat(v2.get("origin").asString()).isEqualTo("edited");
        JsonNode exp = v2.at("/content/sections").valueStream().filter(s -> s.get("kind").asString().equals("experience"))
                .findFirst().orElseThrow();
        assertThat(exp.at("/items/0/bullets/0/userAuthored").asBoolean()).isTrue();
        assertThat(exp.at("/items/0/bullets/1/userAuthored").asBoolean()).isFalse();

        ((ObjectNode) bullets.get(1)).set("factIds", mapper.valueToTree(List.of("00000000-0000-7000-8000-000000000000")));
        mvc.perform(Api.post(uid, "/api/v1/resumes/{id}/versions",
                mapper.writeValueAsString(Map.of("parentVersionId", vid, "content", content)), rid))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("https://careerforge.dev/problems/unknown-fact"));
        assertThat(json(mvc.perform(Api.get(uid, "/api/v1/resumes/{id}", rid))).get("versions").size()).isEqualTo(2);
    }

    /** Builds a polish answer from the facts in the prompt, injecting fabrications into two bullets and the summary. */
    static String polishAnswer(String requestBody, JsonMapper mapper) {
        JsonNode req = mapper.readTree(requestBody);
        String user = req.at("/messages/1/content").asString();
        String bulletsPart = user.substring(user.indexOf("BULLETS"));
        Map<String, String> facts = new LinkedHashMap<>();
        Matcher m = Pattern.compile("(?m)^(F\\d+): (.+?)(?:   \\[role: .*])?$").matcher(bulletsPart);
        while (m.find()) facts.put(m.group(1), m.group(2));
        List<String> contextIds = new ArrayList<>();
        Matcher c = Pattern.compile("(?m)^(F\\d+): ").matcher(user.substring(0, user.indexOf("BULLETS")));
        while (c.find()) contextIds.add(c.group(1));
        List<Map<String, Object>> out = new ArrayList<>();
        facts.forEach((id, text) -> {
            String t = text;
            if (text.startsWith("Reduced p95")) t = "Cut p95 API latency from 800ms to 0.2s by adding Redis caching";
            if (text.startsWith("Designed an event-driven")) t = text.replace(".", "") + ", cutting infrastructure costs by 45%";
            if (text.startsWith("Mentored 4")) t = "Mentored four engineers and led design reviews for the payments team at Google";
            out.add(Map.of("factIds", List.of(id), "text", t));
        });
        return mapper.writeValueAsString(Map.of(
                "summary", Map.of("text", "Backend engineer building payment platforms in Java and Rust for fintech companies.",
                        "factIds", contextIds),
                "bullets", out));
    }

    @Test
    void aiPolishKeepsGuardedRewritesAndFallsBackToOriginalFacts() throws Exception {
        String uid = Api.uid();
        mvc.perform(Api.patch(uid, "/api/v1/me/settings", "{\"aiConsent\":true}")).andExpect(status().isOk());
        mvc.perform(Api.post(uid, "/api/v1/ai/providers", """
                {"displayName":"Stub","baseUrl":"%s","modelSmall":"s","modelLarge":"l","apiKey":"sk-test-0000000000"}"""
                .formatted(stub.baseUrl()))).andExpect(status().isCreated());
        stub.dynamic = body -> polishAnswer(body, mapper);

        JsonNode g = json(mvc.perform(Api.post(uid, "/api/v1/resumes/generate",
                "{\"profileId\":\"" + profile(uid) + "\",\"ai\":true}")).andExpect(status().isAccepted()));
        String rid = g.at("/resume/id").asString();
        worker.drain();
        JsonNode job = json(mvc.perform(Api.get(uid, "/api/v1/jobs/{id}", g.get("jobId").asString())));
        assertThat(job.get("status").asString()).isEqualTo("succeeded");
        assertThat(stub.requests).hasSize(3); // first answer + 2 regeneration requests with the violations
        assertThat(stub.requests.get(1)).contains("45").contains("Google");
        assertThat(stub.requests.get(0)).contains("\"model\":\"l\""); // polish uses the large tier
        // 6 bullets: 1 accepted rewrite, 2 rejected (fall back to the fact), 3 returned unchanged (not counted as rewrites)
        assertThat(job.at("/result/bulletsRewritten").asInt()).isEqualTo(1);
        assertThat(job.at("/result/bulletsKeptOriginal").asInt()).isEqualTo(5);
        assertThat(job.at("/result/summaryWritten").asBoolean()).isFalse();
        assertThat(job.at("/result/rejected").toString()).contains("45%").contains("Google").contains("Rust");

        String newVid = job.at("/result/versionId").asString();
        JsonNode v = json(mvc.perform(Api.get(uid, "/api/v1/resumes/{id}/versions/{v}", rid, newVid)));
        assertThat(v.get("versionNo").asInt()).isEqualTo(2);
        assertThat(v.at("/provenance/promptId").asString()).isEqualTo("resume-polish");
        assertThat(v.at("/provenance/promptVersion").asString()).isEqualTo("v1");
        String text = v.get("content").toString();
        assertThat(text).contains("Cut p95 API latency from 800ms to 0.2s by adding Redis caching")
                .contains("handling 2M events/day.") // original kept
                .contains("Mentored 4 engineers and led design reviews for the payments team.")
                .doesNotContain("45%").doesNotContain("Google").doesNotContain("Rust");
    }

    @Test
    void resumesAreInvisibleToOtherUsers() throws Exception {
        String a = Api.uid(), b = Api.uid();
        JsonNode g = generate(a, profile(a), "");
        String rid = g.at("/resume/id").asString(), vid = g.at("/version/id").asString();
        mvc.perform(Api.get(b, "/api/v1/resumes/{id}", rid)).andExpect(status().isNotFound());
        mvc.perform(Api.get(b, "/api/v1/resumes/{id}/versions/{v}", rid, vid)).andExpect(status().isNotFound());
        mvc.perform(Api.get(b, "/api/v1/resumes/{id}/versions/{v}/preview", rid, vid)).andExpect(status().isNotFound());
        mvc.perform(Api.get(b, "/api/v1/resumes/{id}/versions/{v}/export", rid, vid)).andExpect(status().isNotFound());
        mvc.perform(Api.post(b, "/api/v1/resumes/{id}/versions",
                "{\"parentVersionId\":\"" + vid + "\",\"content\":{\"header\":{}}}", rid)).andExpect(status().isNotFound());
        mvc.perform(Api.delete(b, "/api/v1/resumes/{id}", rid)).andExpect(status().isNotFound());
        mvc.perform(Api.post(b, "/api/v1/resumes/generate", "{\"profileId\":\"" + g.at("/version/sourceSnapshotId").asString() + "\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(Api.get(b, "/api/v1/resumes")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(Api.delete(a, "/api/v1/resumes/{id}", rid)).andExpect(status().isNoContent());
        mvc.perform(Api.get(a, "/api/v1/resumes/{id}", rid)).andExpect(status().isNotFound());
    }
}
