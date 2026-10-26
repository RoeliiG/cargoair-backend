package be.kdg.cargoair.loading.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeightTest {

    @Test
    void kilogramsStayTheSame() {
        Weight weight = new Weight(new BigDecimal("1500"), WeightUnit.KG);

        assertEquals(0, new BigDecimal("1500").compareTo(weight.inKilograms()));
    }

    @Test
    void poundsAreConvertedWithoutRounding() {
        Weight weight = new Weight(new BigDecimal("1000"), WeightUnit.LB);

        assertEquals(0, new BigDecimal("453.59237").compareTo(weight.inKilograms()));
    }

    @Test
    void zeroWeightIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Weight(BigDecimal.ZERO, WeightUnit.KG));
    }

    @Test
    void negativeWeightIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Weight(new BigDecimal("-5"), WeightUnit.KG));
    }

    @Test
    void missingUnitIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Weight(new BigDecimal("100"), null));
    }
}
