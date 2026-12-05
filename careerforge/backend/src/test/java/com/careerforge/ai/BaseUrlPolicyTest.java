package com.careerforge.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.careerforge.shared.web.ApiException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BaseUrlPolicyTest {
    final BaseUrlPolicy strict = new BaseUrlPolicy(false);

    @ParameterizedTest
    @ValueSource(strings = {
            "http://8.8.8.8/v1",                 // plain http
            "https://127.0.0.1/v1",              // loopback
            "https://localhost/v1",
            "https://10.1.2.3/v1",               // private
            "https://172.16.0.1/v1",
            "https://192.168.1.10/v1",
            "https://169.254.169.254/latest",    // cloud metadata
            "https://100.64.0.1/v1",             // CGNAT
            "https://0.0.0.0/v1",
            "https://[::1]/v1",
            "https://[fd00::1]/v1",              // IPv6 unique local
            "https://[::ffff:127.0.0.1]/v1",     // IPv4-mapped loopback
            "https://user:pw@8.8.8.8/v1",        // credentials in URL
            "https://8.8.8.8/v1?x=1",
            "ftp://8.8.8.8/v1",
            "not a url"
    })
    void rejectsUnsafeUrls(String url) {
        assertThatThrownBy(() -> strict.validate(url)).isInstanceOf(ApiException.class)
                .extracting(e -> ((ApiException) e).type()).isEqualTo("invalid-base-url");
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://8.8.8.8/v1", "https://1.1.1.1:8443/openai/v1/", "https://[2001:4860:4860::8888]/v1"})
    void acceptsPublicHttps(String url) {
        assertThat(strict.validate(url)).startsWith("https://").doesNotEndWith("/");
    }

    @org.junit.jupiter.api.Test
    void devModeAllowsLocalHttp() {
        assertThat(new BaseUrlPolicy(true).validate("http://127.0.0.1:11434/v1")).isEqualTo("http://127.0.0.1:11434/v1");
    }

    @org.junit.jupiter.api.Test
    void devModeIsRefusedUnderProdProfile() {
        var prod = new org.springframework.mock.env.MockEnvironment();
        prod.setActiveProfiles("prod");
        assertThatThrownBy(() -> new BaseUrlPolicy(true, prod)).isInstanceOf(IllegalStateException.class);
        assertThat(new BaseUrlPolicy(false, prod).validate("https://8.8.8.8/v1/")).isEqualTo("https://8.8.8.8/v1");
        assertThat(new BaseUrlPolicy(true, new org.springframework.mock.env.MockEnvironment())
                .validate("http://127.0.0.1:11434/v1")).isEqualTo("http://127.0.0.1:11434/v1");
    }
}
