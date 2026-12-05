package com.careerforge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.careerforge.documents.DocumentKind;
import com.careerforge.documents.Fixtures;
import com.careerforge.support.Api;
import com.careerforge.support.IntegrationTest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Cross-tenant isolation: user A owns one of every resource; user B calls every endpoint that takes a resource id with
 * A's ids and must get 404 (never 403, which would confirm the id exists). The endpoint list is discovered from the
 * MVC handler mappings, so a new id-scoped endpoint fails this test until it is added here.
 */
@IntegrationTest
class CrossTenantIsolationIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired JsonMapper mapper;
    @Autowired JdbcClient jdbc;
    @Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mappings;

    @Test
    void everyIdScopedEndpointHidesOtherUsersResources() throws Exception {
        String owner = Api.uid(), intruder = Api.uid();
        Ids a = fixtures(owner);
        enableAi(intruder); // so AI-gated endpoints reach their ownership check instead of failing on AI readiness

        String version = json(mvc.perform(Api.get(owner, "/api/v1/resumes/{id}/versions/{v}", a.resume, a.version))).toString();
        String versionBody = mapper.createObjectNode().put("parentVersionId", a.version)
                .put("templateId", "classic").set("content", mapper.readTree(version).get("content")).toString();
        String provider = """
                {"displayName":"X","baseUrl":"https://api.example.com/v1","modelSmall":"s","modelLarge":"l"}""";

        Map<String, MockHttpServletRequestBuilder> calls = new LinkedHashMap<>();
        calls.put("GET /api/v1/profiles/{id}", Api.get(intruder, "/api/v1/profiles/{id}", a.profile));
        calls.put("PUT /api/v1/profiles/{id}", Api.put(intruder, "/api/v1/profiles/{id}", "{\"content\":{}}", a.profile)
                .header("If-Match", "\"0\""));
        calls.put("DELETE /api/v1/profiles/{id}", Api.delete(intruder, "/api/v1/profiles/{id}", a.profile));
        calls.put("GET /api/v1/profiles/{id}/experience", Api.get(intruder, "/api/v1/profiles/{id}/experience", a.profile));
        calls.put("GET /api/v1/imports/{id}", Api.get(intruder, "/api/v1/imports/{id}", a.upload));
        calls.put("POST /api/v1/imports/{id}/ai-extraction", Api.post(intruder, "/api/v1/imports/{id}/ai-extraction", "{}", a.upload));
        calls.put("POST /api/v1/imports/{id}/apply", Api.post(intruder, "/api/v1/imports/{id}/apply", "{\"mode\":\"create\"}", a.upload));
        calls.put("DELETE /api/v1/imports/{id}", Api.delete(intruder, "/api/v1/imports/{id}", a.upload));
        calls.put("GET /api/v1/jobs/{id}", Api.get(intruder, "/api/v1/jobs/{id}", a.job));
        calls.put("DELETE /api/v1/jobs/{id}", Api.delete(intruder, "/api/v1/jobs/{id}", a.job));
        calls.put("PUT /api/v1/ai/providers/{id}", Api.put(intruder, "/api/v1/ai/providers/{id}", provider, a.provider));
        calls.put("DELETE /api/v1/ai/providers/{id}", Api.delete(intruder, "/api/v1/ai/providers/{id}", a.provider));
        calls.put("DELETE /api/v1/ai/providers/{id}/key", Api.delete(intruder, "/api/v1/ai/providers/{id}/key", a.provider));
        calls.put("POST /api/v1/ai/providers/{id}/test", Api.post(intruder, "/api/v1/ai/providers/{id}/test", "{}", a.provider));
        calls.put("GET /api/v1/resumes/{id}", Api.get(intruder, "/api/v1/resumes/{id}", a.resume));
        calls.put("PATCH /api/v1/resumes/{id}", Api.patch(intruder, "/api/v1/resumes/{id}", "{\"name\":\"mine\"}", a.resume));
        calls.put("DELETE /api/v1/resumes/{id}", Api.delete(intruder, "/api/v1/resumes/{id}", a.resume));
        calls.put("GET /api/v1/resumes/{id}/versions/{vid}", Api.get(intruder, "/api/v1/resumes/{id}/versions/{v}", a.resume, a.version));
        calls.put("POST /api/v1/resumes/{id}/versions", Api.post(intruder, "/api/v1/resumes/{id}/versions", versionBody, a.resume));
        calls.put("POST /api/v1/resumes/{id}/versions/{vid}/polish",
                Api.post(intruder, "/api/v1/resumes/{id}/versions/{v}/polish", "{}", a.resume, a.version));
        calls.put("GET /api/v1/resumes/{id}/versions/{vid}/preview",
                Api.get(intruder, "/api/v1/resumes/{id}/versions/{v}/preview", a.resume, a.version));
        calls.put("GET /api/v1/resumes/{id}/versions/{vid}/export",
                Api.get(intruder, "/api/v1/resumes/{id}/versions/{v}/export", a.resume, a.version).param("format", "pdf"));

        assertThat(calls.keySet()).as("every id-scoped endpoint must be covered").containsExactlyInAnyOrderElementsOf(idScopedEndpoints());

        for (var call : calls.entrySet()) {
            int code = mvc.perform(call.getValue()).andReturn().getResponse().getStatus();
            assertThat(code).as(call.getKey()).isEqualTo(404);
        }

        // ids smuggled in request bodies
        mvc.perform(Api.post(intruder, "/api/v1/resumes/generate", "{\"profileId\":\"" + a.profile + "\"}"))
                .andExpect(status().isNotFound());
        Ids b = fixtures(intruder);
        mvc.perform(Api.post(intruder, "/api/v1/imports/{id}/apply",
                "{\"mode\":\"merge\",\"profileId\":\"" + a.profile + "\",\"expectedVersion\":0}", b.upload)).andExpect(status().isNotFound());
        mvc.perform(Api.post(intruder, "/api/v1/resumes/{id}/versions", versionBody, b.resume)).andExpect(status().isNotFound());

        // the owner's data is untouched
        mvc.perform(Api.get(owner, "/api/v1/profiles/{id}", a.profile)).andExpect(status().isOk());
        mvc.perform(Api.get(owner, "/api/v1/imports/{id}", a.upload)).andExpect(status().isOk());
        mvc.perform(Api.get(owner, "/api/v1/jobs/{id}", a.job)).andExpect(status().isOk());
        JsonNode resume = json(mvc.perform(Api.get(owner, "/api/v1/resumes/{id}", a.resume)).andExpect(status().isOk()));
        assertThat(resume.get("name").asString()).isNotEqualTo("mine");
        assertThat(resume.get("versions").size()).isEqualTo(1);
        JsonNode providers = json(mvc.perform(Api.get(owner, "/api/v1/ai/providers")));
        assertThat(providers.get(0).get("hasKey").asBoolean()).isTrue();
        assertThat(providers.get(0).get("displayName").asString()).isEqualTo("Owner's provider");
    }

    private Set<String> idScopedEndpoints() {
        Set<String> out = new TreeSet<>();
        mappings.getHandlerMethods().keySet().forEach(info -> info.getPatternValues().stream()
                .filter(p -> p.startsWith("/api/") && p.contains("{"))
                .forEach(p -> info.getMethodsCondition().getMethods().forEach(m -> out.add(m.name() + " " + p))));
        return out;
    }

    private record Ids(String profile, String upload, String resume, String version, String provider, UUID job) {}

    private Ids fixtures(String uid) throws Exception {
        var file = new MockMultipartFile("file", "cv.docx", DocumentKind.DOCX.mimeType, Fixtures.docx(Fixtures.RESUME));
        String upload = json(mvc.perform(Api.auth(MockMvcRequestBuilders.multipart("/api/v1/imports/resume").file(file), uid))
                .andExpect(status().isCreated())).get("id").asString();
        String profile = json(mvc.perform(Api.post(uid, "/api/v1/imports/{id}/apply", "{\"mode\":\"create\"}", upload))
                .andExpect(status().isOk())).get("profileId").asString();
        JsonNode generated = json(mvc.perform(Api.post(uid, "/api/v1/resumes/generate", "{\"profileId\":\"" + profile + "\"}"))
                .andExpect(status().isCreated()));
        String provider = json(mvc.perform(Api.post(uid, "/api/v1/ai/providers", """
                {"displayName":"Owner's provider","baseUrl":"https://api.example.com/v1","modelSmall":"s","modelLarge":"l",
                 "apiKey":"sk-owner-0000000000"}""")).andExpect(status().isCreated())).get("id").asString();
        UUID userId = jdbc.sql("select id from users where firebase_uid = :u").param("u", uid).query(UUID.class).single();
        UUID job = UUID.randomUUID();
        jdbc.sql("insert into background_jobs (id, user_id, type, payload, status, run_after, created_at) "
                + "values (:id, :u, 'resume-polish', '{}'::jsonb, 'queued', now() + interval '1 day', now())")
                .param("id", job).param("u", userId).update();
        return new Ids(profile, upload, generated.at("/resume/id").asString(), generated.at("/version/id").asString(), provider, job);
    }

    private void enableAi(String uid) throws Exception {
        mvc.perform(Api.patch(uid, "/api/v1/me/settings", "{\"aiConsent\":true}")).andExpect(status().isOk());
        mvc.perform(Api.post(uid, "/api/v1/ai/providers", """
                {"displayName":"Intruder","baseUrl":"https://api.example.com/v1","modelSmall":"s","modelLarge":"l",
                 "apiKey":"sk-intruder-000000000"}""")).andExpect(status().isCreated());
    }

    private JsonNode json(ResultActions r) throws Exception {
        return mapper.readTree(r.andReturn().getResponse().getContentAsString());
    }
}
