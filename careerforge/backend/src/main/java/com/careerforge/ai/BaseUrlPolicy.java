package com.careerforge.ai;

import com.careerforge.shared.web.ApiException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

/**
 * SSRF guard for user-supplied provider base URLs: HTTPS only, no credentials in the URL, and every resolved
 * address must be public. Checked when a provider is saved and again before each call (DNS can change).
 * Local endpoints (e.g. Ollama on a developer machine) require {@code careerforge.ai.allow-private-base-urls=true},
 * which the application refuses under the {@code prod} profile.
 */
@Component
public class BaseUrlPolicy {
    private final boolean allowPrivate;

    @Autowired
    public BaseUrlPolicy(@Value("${careerforge.ai.allow-private-base-urls:false}") boolean allowPrivate, Environment env) {
        this(allowPrivate);
        if (allowPrivate && env.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalStateException("careerforge.ai.allow-private-base-urls must not be enabled in prod");
        }
    }

    /** For tests and code outside Spring; does not check the active profile. */
    public BaseUrlPolicy(boolean allowPrivate) {
        this.allowPrivate = allowPrivate;
    }

    public String validate(String raw) {
        URI uri;
        try {
            uri = URI.create(raw.strip());
        } catch (RuntimeException e) {
            throw invalid("The base URL is not a valid URL.");
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw invalid("The base URL must be of the form https://host[:port]/path.");
        }
        if (!scheme.equals("https") && !(allowPrivate && scheme.equals("http"))) {
            throw invalid("The base URL must use https.");
        }
        if (!allowPrivate) checkPublic(uri.getHost());
        return uri.toString().replaceAll("/+$", "");
    }

    void checkPublic(String host) {
        InetAddress[] addrs;
        try {
            addrs = InetAddress.getAllByName(host);
        } catch (UnknownHostException e) {
            throw invalid("The host " + host + " could not be resolved.");
        }
        for (InetAddress a : addrs) {
            if (!isPublic(a)) throw invalid("The base URL must point to a public internet address.");
        }
    }

    static boolean isPublic(InetAddress a) {
        if (a.isAnyLocalAddress() || a.isLoopbackAddress() || a.isLinkLocalAddress() || a.isSiteLocalAddress()
                || a.isMulticastAddress()) return false;
        byte[] b = a.getAddress();
        if (a instanceof Inet4Address) {
            int b0 = b[0] & 0xff, b1 = b[1] & 0xff;
            if (b0 == 0 || b0 >= 224) return false;                    // "this network", multicast, reserved
            if (b0 == 100 && b1 >= 64 && b1 <= 127) return false;     // carrier-grade NAT 100.64/10
            if (b0 == 192 && b1 == 0 && (b[2] & 0xff) == 0) return false; // 192.0.0/24
            if (b0 == 198 && (b1 == 18 || b1 == 19)) return false;    // benchmarking
        } else if (a instanceof Inet6Address) {
            if ((b[0] & 0xfe) == 0xfc) return false;                  // unique local fc00::/7
            boolean mapped = true;                                     // ::ffff:a.b.c.d
            for (int i = 0; i < 10; i++) mapped &= b[i] == 0;
            if (mapped && (b[10] & 0xff) == 0xff && (b[11] & 0xff) == 0xff) {
                try {
                    return isPublic(InetAddress.getByAddress(new byte[] {b[12], b[13], b[14], b[15]}));
                } catch (UnknownHostException e) {
                    return false;
                }
            }
        }
        return true;
    }

    private static ApiException invalid(String detail) {
        return ApiException.badRequest("invalid-base-url", detail);
    }
}
