package com.careerforge.profile;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.careerforge.support.Api;
import com.careerforge.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class ProfileApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JsonMapper mapper;

    static final String PROFILE = """
            {"name":"Master","content":{
              "contact":{"fullName":"Asha Rao","email":"asha@example.test"},
              "headline":"Backend Engineer",
              "employments":[{"company":"Acme","title":"Senior Engineer","start":"2020-01","current":true,
                 "achievements":[{"text":"Built Kafka event pipeline in Java processing 1M events/day"}]}],
              "skills":[{"name":"k8s"},{"name":"Kubernetes"},{"name":"Java"}]
            }}""";

    JsonNode create(String uid) throws Exception {
        String body = mvc.perform(Api.post(uid, "/api/v1/profiles", PROFILE))
                .andExpect(status().isCreated()).andExpect(header().string(HttpHeaders.ETAG, "\"0\""))
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body);
    }

    @Test
    void createNormalizesAndDerivesSkills() throws Exception {
        JsonNode p = create(Api.uid());
        JsonNode emp = p.at("/content/employments/0");
        org.assertj.core.api.Assertions.assertThat(emp.get("id").asString()).isNotBlank();
        org.assertj.core.api.Assertions.assertThat(emp.at("/achievements/0/skillIds").toString()).contains("kafka", "java");
        // k8s and Kubernetes collapse to one taxonomy skill
        org.assertj.core.api.Assertions.assertThat(p.at("/content/skills").size()).isEqualTo(2);
        org.assertj.core.api.Assertions.assertThat(p.at("/content/skills/0/skillId").asString()).isEqualTo("kubernetes");
        org.assertj.core.api.Assertions.assertThat(p.at("/master").asBoolean()).isTrue();
    }

    @Test
    void optimisticLockingRejectsStaleWrites() throws Exception {
        String uid = Api.uid();
        String id = create(uid).get("id").asString();
        String update = "{\"content\":{\"headline\":\"Staff Engineer\"}}";
        mvc.perform(Api.put(uid, "/api/v1/profiles/{id}", update, id).header(HttpHeaders.IF_MATCH, "\"0\""))
                .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(2)).andExpect(header().string(HttpHeaders.ETAG, "\"1\""));
        mvc.perform(Api.put(uid, "/api/v1/profiles/{id}", update, id).header(HttpHeaders.IF_MATCH, "\"0\""))
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.type").value("https://careerforge.dev/problems/version-conflict"));
    }

    @Test
    void usersCannotSeeOrModifyOthersProfiles() throws Exception {
        String owner = Api.uid();
        String intruder = Api.uid();
        String id = create(owner).get("id").asString();
        mvc.perform(Api.get(intruder, "/api/v1/profiles/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(Api.put(intruder, "/api/v1/profiles/{id}", "{\"content\":{}}", id)).andExpect(status().isNotFound());
        mvc.perform(Api.delete(intruder, "/api/v1/profiles/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(Api.get(intruder, "/api/v1/profiles/{id}/experience", id)).andExpect(status().isNotFound());
        mvc.perform(Api.get(intruder, "/api/v1/profiles")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(Api.get(owner, "/api/v1/profiles/{id}", id)).andExpect(status().isOk());
    }

    @Test
    void invalidInputIsRejectedWithProblemDetails() throws Exception {
        String uid = Api.uid();
        mvc.perform(Api.post(uid, "/api/v1/profiles", "{\"content\":{\"employments\":[{\"company\":\"\",\"title\":\"x\"}]}}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Validation failed"));
        mvc.perform(Api.post(uid, "/api/v1/profiles", "{\"content\":{\"employments\":[{\"company\":\"A\",\"title\":\"x\",\"start\":\"2022-05\",\"end\":\"2021-01\"}]}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://careerforge.dev/problems/invalid-date-range"));
    }

    @Test
    void secondMasterIsRejectedAndExperienceIsComputed() throws Exception {
        String uid = Api.uid();
        String id = create(uid).get("id").asString();
        mvc.perform(Api.post(uid, "/api/v1/profiles", "{\"master\":true}")).andExpect(status().isConflict());
        mvc.perform(Api.get(uid, "/api/v1/profiles/{id}/experience", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalMonths").isNumber())
                .andExpect(jsonPath("$.bySkill.kafka.months").isNumber());
    }

    @Test
    void exportContainsProfileAndDeleteRemovesEverything() throws Exception {
        String uid = Api.uid();
        create(uid);
        mvc.perform(Api.get(uid, "/api/v1/me/export")).andExpect(status().isOk())
                .andExpect(jsonPath("$.profiles[0].content.contact.fullName").value("Asha Rao"));
        mvc.perform(Api.delete(uid, "/api/v1/me")).andExpect(status().isNoContent());
        // a fresh token re-provisions an empty account
        mvc.perform(Api.get(uid, "/api/v1/profiles")).andExpect(jsonPath("$.length()").value(0));
    }
}
