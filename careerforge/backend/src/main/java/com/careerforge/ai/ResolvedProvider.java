package com.careerforge.ai;

import java.math.BigDecimal;

/** A provider ready to call, with its decrypted key held only in memory for the duration of a task. */
public record ResolvedProvider(String id, String name, String kind, String baseUrl, String apiKey, String modelSmall,
                               String modelLarge, boolean supportsJsonSchema, KeySource keySource,
                               BigDecimal priceInPerMtok, BigDecimal priceOutPerMtok, Integer dailyTokenCap) {

    public enum KeySource { PLATFORM, BYOK }

    public String model(ModelTier tier) {
        return tier == ModelTier.LARGE ? modelLarge : modelSmall;
    }

    @Override
    public String toString() { // never print the key
        return "ResolvedProvider[" + name + ", " + baseUrl + ", " + keySource + "]";
    }
}
