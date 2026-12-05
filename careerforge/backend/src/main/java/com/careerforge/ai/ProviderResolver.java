package com.careerforge.ai;

import com.careerforge.shared.crypto.SecretCipher;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Resolution order: the user's enabled BYOK providers by priority, then enabled platform providers by priority. */
@Component
public class ProviderResolver {
    private final AiProviderConfigRepository repo;
    private final AiProperties props;
    private final SecretCipher cipher;

    private final BaseUrlPolicy urlPolicy;

    public ProviderResolver(AiProviderConfigRepository repo, AiProperties props, SecretCipher cipher, BaseUrlPolicy urlPolicy) {
        this.urlPolicy = urlPolicy;
        this.repo = repo;
        this.props = props;
        this.cipher = cipher;
    }

    public List<ResolvedProvider> resolve(UUID userId) {
        List<ResolvedProvider> out = new ArrayList<>();
        for (var r : repo.list(userId)) {
            if (!r.enabled()) continue;
            try {
                urlPolicy.validate(r.baseUrl()); // re-checked at call time: DNS may have changed since it was saved
            } catch (RuntimeException e) {
                continue;
            }
            String key = r.keyCiphertext() == null ? null : cipher.decrypt(r.keyCiphertext(), aad(userId, r.id()));
            out.add(new ResolvedProvider("byok:" + r.id(), r.displayName(), r.kind(), r.baseUrl(), key, r.modelSmall(),
                    r.modelLarge(), r.supportsJsonSchema(), ResolvedProvider.KeySource.BYOK, r.priceIn(), r.priceOut(),
                    r.dailyTokenCap()));
        }
        props.platformProviders().stream().filter(AiProperties.PlatformProvider::enabled)
                .sorted(Comparator.comparingInt(AiProperties.PlatformProvider::priority))
                .forEach(p -> out.add(new ResolvedProvider("platform:" + p.name(), p.name(), "openai_compatible", p.baseUrl(),
                        p.apiKey(), p.modelSmall(), p.modelLarge(), p.supportsJsonSchema(),
                        ResolvedProvider.KeySource.PLATFORM, p.priceInPerMtok(), p.priceOutPerMtok(), null)));
        return out;
    }

    public boolean anyAvailable(UUID userId) {
        return !resolve(userId).isEmpty();
    }

    /** Binds ciphertext to its owner and row, so a copied blob cannot be decrypted under another user or row. */
    static String aad(UUID userId, UUID rowId) {
        return "ai-provider:" + userId + ":" + rowId;
    }
}
