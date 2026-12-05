package com.careerforge.documents;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.careerforge.jobs.JobWorker;
import com.careerforge.support.Api;
import com.careerforge.support.IntegrationTest;
import com.careerforge.support.StubAiServer;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
@ExtendWith(OutputCaptureExtension.class)
class AiImportIntegrationTest {
    static final String API_KEY = "sk-test-SECRET-0123456789abcdef";
    static StubAiServer stub;

    @Autowired MockMvc mvc;
    @Autowired JsonMapper mapper;
    @Autowired JobWorker worker;
    @Autowired JdbcClient jdbc;

    @BeforeAll
    static void startStub() throws Exception {
        stub = new StubAiServer();
    }

    @AfterAll
    static void stopStub() {
        stub.close();
    }

    @BeforeEach
    void reset() {
        stub.reset();
        worker.drain(); // leave no jobs from other tests behind
    }

    // ---- helpers ---------------------------------------------------------------------------------------------

    JsonNode json(ResultActions r) throws Exception {
        return mapper.readTree(r.andReturn().getResponse().getContentAsString());
    }

    ResultActions upload(String uid, boolean ai) throws Exception {
        var file = new MockMultipartFile("file", "cv.docx", DocumentKind.DOCX.mimeType, Fixtures.docx(Fixtures.RESUME));
        return mvc.perform(Api.auth(MockMvcRequestBuilders.multipart("/api/v1/imports/resume").file(file)
                .param("ai", String.valueOf(ai)), uid));
    }

    void consent(String uid) throws Exception {
        mvc.perform(Api.patch(uid, "/api/v1/me/settings", "{\"aiConsent\":true}")).andExpect(status().isOk());
    }

    String addProvider(String uid, Integer dailyCap) throws Exception {
        String body = """
                {"displayName":"Stub","baseUrl":"%s","modelSmall":"stub-small","modelLarge":"stub-large",
                 "apiKey":"%s"%s}""".formatted(stub.baseUrl(), API_KEY, dailyCap == null ? "" : ",\"dailyTokenCap\":" + dailyCap);
        return json(mvc.perform(Api.post(uid, "/api/v1/ai/providers", body)).andExpect(status().isCreated()))
                .get("id").asString();
    }

    /** A plausible model answer: mostly faithful, plus one invented employer and one invented skill. */
    String aiAnswer() {
        return mapper.writeValueAsString(Map.of(
                "contact", Map.of("fullName", "Priya Sharma", "email", "priya.sharma@example.test"),
                "headline", "Senior Backend Engineer",
                "links", List.of(),
                "employments", List.of(
                        Map.of("company", "Finly Payments", "title", "Senior Software Engineer", "start", "2021-01",
                                "current", true, "evidence", "Senior Software Engineer | Finly Payments | Bengaluru, India",
                                "achievements", List.of(Map.of("text",
                                        "Mentored 4 engineers and led design reviews for the payments team.", "kind", "leadership"))),
                        Map.of("company", "Ledgerly", "title", "Software Engineer", "start", "2018-07", "end", "2020-12",
                                "evidence", "Software Engineer — Ledgerly", "achievements", List.of()),
                        Map.of("company", "Infosys", "title", "Technical Lead", "start", "2015-01", "end", "2018-06",
                                "evidence", "Technical Lead, Infosys", "achievements", List.of())),
                "educations", List.of(Map.of("institution", "National Institute of Technology Trichy", "degree", "B.Tech",
                        "evidence", "B.Tech in Computer Science, National Institute of Technology Trichy, 2014 – 2018")),
                "skills", List.of("Java", "Spring Boot", "Kubernetes", "Rust"),
                "certifications", List.of(),
                "projects", List.of()));
    }

    JsonNode job(String uid, String jobId) throws Exception {
        return json(mvc.perform(Api.get(uid, "/api/v1/jobs/{id}", jobId)).andExpect(status().isOk()));
    }

    // ---- tests -----------------------------------------------------------------------------------------------

    @Test
    void deterministicImportWorksWithoutAi() throws Exception {
        String uid = Api.uid();
        JsonNode v = json(upload(uid, false).andExpect(status().isCreated()));
        assertThat(v.get("draftSource").asString()).isEqualTo("deterministic");
        assertThat(v.has("jobId")).isFalse();
        assertThat(v.at("/draft/employments").size()).isEqualTo(2);
        assertThat(v.at("/draft/employments/0/verification").asString()).isEqualTo("imported_unconfirmed");
        assertThat(v.get("rawStored").asBoolean()).isFalse(); // default retention is 0 days
        assertThat(stub.requests).isEmpty();
    }

    @Test
    void aiRequiresConsentThenAProvider() throws Exception {
        String uid = Api.uid();
        upload(uid, true).andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://careerforge.dev/problems/ai-consent-required"));
        consent(uid);
        upload(uid, true).andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("https://careerforge.dev/problems/ai-not-configured"));
        assertThat(jdbc.sql("select count(*) from document_uploads d join users u on u.id = d.user_id where u.firebase_uid = :f")
                .param("f", uid).query(Long.class).single()).isZero(); // nothing stored when refused up front
    }

    @Test
    void aiExtractionRepairsInvalidOutputAndDropsUngroundedFacts(CapturedOutput output) throws Exception {
        String uid = Api.uid();
        consent(uid);
        addProvider(uid, null);
        stub.replyContent("Sure! Here is the data you asked for: {not json", 900, 40)
                .replyContent("```json\n" + aiAnswer() + "\n```", 1000, 600);

        JsonNode v = json(upload(uid, true).andExpect(status().isAccepted()));
        String importId = v.get("id").asString();
        String jobId = v.get("jobId").asString();
        assertThat(job(uid, jobId).get("status").asString()).isEqualTo("queued");

        assertThat(worker.drain()).isEqualTo(1);
        JsonNode j = job(uid, jobId);
        assertThat(j.get("status").asString()).isEqualTo("succeeded");
        assertThat(j.at("/result/droppedItems").asInt()).isEqualTo(2); // Infosys job + Rust
        assertThat(j.at("/result/ai/attempts").asInt()).isEqualTo(2);
        assertThat(j.at("/result/ai/promptVersion").asString()).isEqualTo("v1");

        // the second request carried the repair instruction; both carried the key only in the header
        assertThat(stub.requests).hasSize(2);
        assertThat(stub.requests.get(1)).contains("Your previous output was invalid");
        assertThat(stub.requests.get(0)).contains("\"response_format\"").contains("untrusted DATA").doesNotContain(API_KEY);
        assertThat(stub.authHeaders).containsOnly("Bearer " + API_KEY);

        JsonNode imp = json(mvc.perform(Api.get(uid, "/api/v1/imports/{id}", importId)).andExpect(status().isOk()));
        assertThat(imp.get("draftSource").asString()).isEqualTo("ai");
        assertThat(imp.at("/draft/employments").findValuesAsString("company")).containsExactly("Finly Payments", "Ledgerly");
        assertThat(imp.at("/draft/skills").findValuesAsString("name")).containsExactly("Java", "Spring Boot", "Kubernetes");
        assertThat(imp.get("warnings").toString()).contains("could not be found in your document");

        // usage is logged per call (tokens only)
        assertThat(jdbc.sql("select count(*) from ai_usage_logs l join users u on u.id = l.user_id where u.firebase_uid = :f")
                .param("f", uid).query(Long.class).single()).isEqualTo(2);

        // the key never appears in API responses or logs
        String providers = mvc.perform(Api.get(uid, "/api/v1/ai/providers")).andReturn().getResponse().getContentAsString();
        assertThat(providers).doesNotContain(API_KEY).contains("\"keyLast4\":\"cdef\"").contains("\"hasKey\":true");
        assertThat(output.getAll()).doesNotContain(API_KEY);
        byte[] stored = jdbc.sql("select api_key_ciphertext from ai_provider_configs p join users u on u.id = p.user_id "
                + "where u.firebase_uid = :f").param("f", uid).query(byte[].class).single();
        assertThat(new String(stored, java.nio.charset.StandardCharsets.ISO_8859_1)).doesNotContain(API_KEY);

        // a second extraction of the same document is served from the cache, without calling the provider
        String job2 = json(mvc.perform(Api.post(uid, "/api/v1/imports/{id}/ai-extraction", "", importId))
                .andExpect(status().isAccepted())).get("jobId").asString();
        worker.drain();
        assertThat(job(uid, job2).at("/result/ai/cacheHit").asBoolean()).isTrue();
        assertThat(stub.requests).hasSize(2);
    }

    @Test
    void outputThatNeverValidatesFailsTheJobWithoutChangingTheDraft() throws Exception {
        String uid = Api.uid();
        consent(uid);
        addProvider(uid, null);
        stub.replyContent("{\"employments\": \"nope\"}", 100, 10)
                .replyContent("{\"employments\": \"still nope\"}", 100, 10)
                .replyContent("[]", 100, 10);
        JsonNode v = json(upload(uid, true).andExpect(status().isAccepted()));
        worker.drain();
        JsonNode j = job(uid, v.get("jobId").asString());
        assertThat(j.get("status").asString()).isEqualTo("failed");
        assertThat(j.at("/error/type").asString()).isEqualTo("ai-failed");
        assertThat(stub.requests).hasSize(3); // 1 + 2 repair attempts, then stop
        JsonNode imp = json(mvc.perform(Api.get(uid, "/api/v1/imports/{id}", v.get("id").asString())));
        assertThat(imp.get("draftSource").asString()).isEqualTo("deterministic");
    }

    @Test
    void providerAuthErrorFailsWithHelpfulMessage() throws Exception {
        String uid = Api.uid();
        consent(uid);
        addProvider(uid, null);
        stub.replyStatus(401);
        JsonNode v = json(upload(uid, true).andExpect(status().isAccepted()));
        worker.drain();
        JsonNode j = job(uid, v.get("jobId").asString());
        assertThat(j.get("status").asString()).isEqualTo("failed");
        assertThat(j.at("/error/detail").asString()).contains("authentication failed");
    }

    @Test
    void byokDailyCapIsEnforced() throws Exception {
        String uid = Api.uid();
        consent(uid);
        addProvider(uid, 1000);
        stub.replyContent(aiAnswer(), 900, 600); // 1,500 tokens: exceeds the cap after this call
        JsonNode first = json(upload(uid, true).andExpect(status().isAccepted()));
        worker.drain();
        assertThat(job(uid, first.get("jobId").asString()).get("status").asString()).isEqualTo("succeeded");

        // different document → no cache hit → quota check applies
        var other = new MockMultipartFile("file", "cv2.docx", DocumentKind.DOCX.mimeType,
                Fixtures.docx(Fixtures.RESUME + "\nLANGUAGES\nEnglish, Hindi"));
        JsonNode second = json(mvc.perform(Api.auth(MockMvcRequestBuilders.multipart("/api/v1/imports/resume").file(other)
                .param("ai", "true"), uid)).andExpect(status().isAccepted()));
        worker.drain();
        JsonNode j = job(uid, second.get("jobId").asString());
        assertThat(j.get("status").asString()).isEqualTo("failed");
        assertThat(j.at("/error/type").asString()).isEqualTo("ai-quota-exceeded");
        assertThat(stub.requests).hasSize(1);
    }

    @Test
    void providerTestEndpointReportsSuccessAndFailure() throws Exception {
        String uid = Api.uid();
        String id = addProvider(uid, null);
        stub.replyContent("{\"ok\":true}", 12, 4).replyStatus(404);
        mvc.perform(Api.post(uid, "/api/v1/ai/providers/{id}/test", "", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true));
        mvc.perform(Api.post(uid, "/api/v1/ai/providers/{id}/test", "", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("model")));
    }

    @Test
    void updatingAProviderWithoutAKeyKeepsTheStoredKey() throws Exception {
        String uid = Api.uid();
        String id = addProvider(uid, null);
        String body = """
                {"displayName":"Renamed","baseUrl":"%s","modelSmall":"a","modelLarge":"b","enabled":true}"""
                .formatted(stub.baseUrl());
        mvc.perform(Api.put(uid, "/api/v1/ai/providers/{id}", body, id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Renamed")).andExpect(jsonPath("$.hasKey").value(true));
        mvc.perform(Api.delete(uid, "/api/v1/ai/providers/{id}/key", id)).andExpect(status().isNoContent());
        mvc.perform(Api.get(uid, "/api/v1/ai/providers")).andExpect(jsonPath("$[0].hasKey").value(false));
    }

    @Test
    void applyCreatesMasterProfileThenMergeSkipsDuplicates() throws Exception {
        String uid = Api.uid();
        String importId = json(upload(uid, false)).get("id").asString();
        JsonNode created = json(mvc.perform(Api.post(uid, "/api/v1/imports/{id}/apply", "{\"mode\":\"create\"}", importId))
                .andExpect(status().isOk()));
        String profileId = created.get("profileId").asString();
        JsonNode profile = json(mvc.perform(Api.get(uid, "/api/v1/profiles/{id}", profileId)));
        assertThat(profile.get("master").asBoolean()).isTrue();
        assertThat(profile.at("/content/employments").size()).isEqualTo(2);
        assertThat(profile.at("/content/skills/0/skillId").isMissingNode()).isFalse(); // normalised on save

        String again = json(upload(uid, false)).get("id").asString();
        JsonNode merged = json(mvc.perform(Api.post(uid, "/api/v1/imports/{id}/apply",
                "{\"mode\":\"merge\",\"profileId\":\"" + profileId + "\"}", again)).andExpect(status().isOk()));
        assertThat(merged.get("itemsAdded").asInt()).isZero();
        assertThat(merged.get("duplicatesSkipped").asInt()).isPositive();
        assertThat(json(mvc.perform(Api.get(uid, "/api/v1/profiles/{id}", profileId))).at("/content/employments").size())
                .isEqualTo(2);
    }

    @Test
    void importsJobsAndProvidersAreInvisibleToOtherUsers() throws Exception {
        String a = Api.uid(), b = Api.uid();
        consent(a);
        String providerId = addProvider(a, null);
        stub.replyContent(aiAnswer(), 10, 10);
        JsonNode v = json(upload(a, true));
        String importId = v.get("id").asString(), jobId = v.get("jobId").asString();

        mvc.perform(Api.get(b, "/api/v1/imports/{id}", importId)).andExpect(status().isNotFound());
        mvc.perform(Api.delete(b, "/api/v1/imports/{id}", importId)).andExpect(status().isNotFound());
        mvc.perform(Api.post(b, "/api/v1/imports/{id}/apply", "{\"mode\":\"create\"}", importId)).andExpect(status().isNotFound());
        mvc.perform(Api.get(b, "/api/v1/jobs/{id}", jobId)).andExpect(status().isNotFound());
        mvc.perform(Api.delete(b, "/api/v1/jobs/{id}", jobId)).andExpect(status().isNotFound());
        mvc.perform(Api.post(b, "/api/v1/ai/providers/{id}/test", "", providerId)).andExpect(status().isNotFound());
        mvc.perform(Api.delete(b, "/api/v1/ai/providers/{id}", providerId)).andExpect(status().isNotFound());
        mvc.perform(Api.get(b, "/api/v1/imports")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(Api.get(b, "/api/v1/ai/providers")).andExpect(jsonPath("$.length()").value(0));
        worker.drain();
    }

    @Test
    void ssrfTargetsAreRejectedWhenPrivateUrlsAreNotAllowed() {
        var policy = new com.careerforge.ai.BaseUrlPolicy(false);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> policy.validate("https://169.254.169.254/v1"))
                .hasMessageContaining("public");
    }
}
