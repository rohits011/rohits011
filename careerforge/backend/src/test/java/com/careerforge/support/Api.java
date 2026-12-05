package com.careerforge.support;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/** Request builders that attach a Bearer token for a given test user. */
public final class Api {
    private Api() {}

    public static MockHttpServletRequestBuilder get(String uid, String path, Object... vars) {
        return auth(MockMvcRequestBuilders.get(path, vars), uid);
    }

    public static MockHttpServletRequestBuilder delete(String uid, String path, Object... vars) {
        return auth(MockMvcRequestBuilders.delete(path, vars), uid);
    }

    public static MockHttpServletRequestBuilder post(String uid, String path, String json, Object... vars) {
        return auth(MockMvcRequestBuilders.post(path, vars), uid).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    public static MockHttpServletRequestBuilder put(String uid, String path, String json, Object... vars) {
        return auth(MockMvcRequestBuilders.put(path, vars), uid).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    public static MockHttpServletRequestBuilder patch(String uid, String path, String json, Object... vars) {
        return auth(MockMvcRequestBuilders.patch(path, vars), uid).contentType(MediaType.APPLICATION_JSON).content(json);
    }

    public static <B extends org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder<B>> B auth(B b, String uid) {
        return b.header(HttpHeaders.AUTHORIZATION, "Bearer " + TestTokens.token(uid));
    }

    public static String uid() {
        return "u-" + java.util.UUID.randomUUID();
    }
}
