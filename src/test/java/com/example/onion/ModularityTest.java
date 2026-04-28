package com.example.onion;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

    @Test
    void verifiesApplicationModuleBoundaries() {
        ApplicationModules.of(OnionDemoApplication.class).verify();
    }
}
