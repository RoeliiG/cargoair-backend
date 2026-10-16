package be.kdg.cargoair;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTests {

    @Test
    void respectsModuleBoundaries() {
        ApplicationModules.of(CargoAirApplication.class)
                .verify();
    }
}
