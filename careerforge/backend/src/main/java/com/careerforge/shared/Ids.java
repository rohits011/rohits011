package com.careerforge.shared;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedEpochGenerator;
import java.util.UUID;

/** Time-ordered UUIDv7 identifiers (index-friendly, generated in the application). */
public final class Ids {
    private static final TimeBasedEpochGenerator GEN = Generators.timeBasedEpochGenerator();

    private Ids() {}

    public static UUID newId() {
        return GEN.generate();
    }
}
