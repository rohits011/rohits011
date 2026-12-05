package com.careerforge;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Fails the build when a module reaches into another module's internals or modules depend on each other cyclically. */
class ModularityTest {
    static final ApplicationModules MODULES = ApplicationModules.of(CareerForgeApplication.class);

    @Test
    void moduleBoundariesAreRespected() {
        MODULES.verify();
    }
}
