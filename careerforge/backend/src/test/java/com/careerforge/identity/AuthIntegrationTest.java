package com.careerforge.identity;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.careerforge.support.Api;
import com.careerforge.support.IntegrationTest;
import com.careerforge.support.TestTokens;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class AuthIntegrationTest {
    @Autowired MockMvc mvc;

    private static final String ISS = "https://securetoken.google.com/" + TestTokens.PROJECT;

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/api/v1/health")).andExpect(status().isOk());
    }

    @Test
    void missingTokenIsRejected() throws Exception {
        mvc.perform(get("/api/v1/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenProvisionsUser() throws Exception {
        String uid = Api.uid();
        mvc.perform(Api.get(uid, "/api/v1/me")).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(uid + "@example.test"))
                .andExpect(jsonPath("$.settings.theme").value("system"))
                .andExpect(jsonPath("$.aiConsentCurrent").value(false));
        // second call resolves the same user
        mvc.perform(Api.get(uid, "/api/v1/me")).andExpect(status().isOk());
    }

    @Test
    void expiredTokenIsRejected() throws Exception {
        String t = TestTokens.token("x", TestTokens.PROJECT, ISS, Instant.now().minusSeconds(3600), Instant.now().minusSeconds(7200));
        mvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + t)).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongAudienceIsRejected() throws Exception {
        String t = TestTokens.token("x", "other-project", ISS, Instant.now().plusSeconds(600), Instant.now());
        mvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + t)).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongIssuerIsRejected() throws Exception {
        String t = TestTokens.token("x", TestTokens.PROJECT, "https://securetoken.google.com/other", Instant.now().plusSeconds(600), Instant.now());
        mvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + t)).andExpect(status().isUnauthorized());
    }

    @Test
    void tamperedTokenIsRejected() throws Exception {
        String t = TestTokens.token("x");
        String tampered = t.substring(0, t.length() - 4) + (t.endsWith("AAAA") ? "BBBB" : "AAAA");
        mvc.perform(get("/api/v1/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + tampered)).andExpect(status().isUnauthorized());
    }

    @Test
    void deleteRequiresRecentSignIn() throws Exception {
        String uid = Api.uid();
        String stale = TestTokens.token(uid, TestTokens.PROJECT, ISS, Instant.now().plusSeconds(600), Instant.now().minusSeconds(3600));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/v1/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + stale))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type").value("https://careerforge.dev/problems/reauth-required"));
    }

    @Test
    void settingsConsentRoundTrip() throws Exception {
        String uid = Api.uid();
        mvc.perform(Api.patch(uid, "/api/v1/me/settings", "{\"aiConsent\":true,\"theme\":\"dark\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.theme").value("dark"))
                .andExpect(jsonPath("$.aiConsentVersion").isNotEmpty());
        mvc.perform(Api.get(uid, "/api/v1/me")).andExpect(jsonPath("$.aiConsentCurrent").value(true));
        mvc.perform(Api.patch(uid, "/api/v1/me/settings", "{\"theme\":\"neon\"}")).andExpect(status().isBadRequest());
    }
}
