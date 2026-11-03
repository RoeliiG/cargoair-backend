package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.Weight;
import be.kdg.cargoair.loading.domain.WeightUnit;
import be.kdg.cargoair.loading.domain.deck.Boeing747FreighterMainDeck;
import be.kdg.cargoair.loading.domain.deck.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LateralBalanceCheckTest {

    private final LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
            BigDecimal.TEN, CheckKind.HARD);
    private final Airport destination = new Airport("JFK");

    @Test
    void differenceExactlyAtTheLimitPasses() {
        CheckResult result = run(uld("1000", WeightUnit.KG, "CL"), uld("1100", WeightUnit.KG, "CR"));

        assertTrue(result.passed());
        assertEquals(CheckKind.HARD, result.kind());
    }

    @Test
    void differenceOverTheLimitFailsWithBothTotalsAndTheMaximum() {
        CheckResult result = run(uld("1000", WeightUnit.KG, "CL"), uld("1101", WeightUnit.KG, "CR"));

        assertFalse(result.passed());
        assertEquals("Left 1000 kg, right 1101 kg, the heavier side may weigh at most 1100 kg", result.reason());
    }

    @Test
    void weightOnOneSideOnlyFails() {
        assertFalse(run(uld("500", WeightUnit.KG, "CR")).passed());
    }

    @Test
    void emptyDeckPasses() {
        assertTrue(run().passed());
    }

    @Test
    void poundsAreConvertedToKilograms() {
        // 2425 lb is about 1099.96 kg
        assertTrue(run(uld("1000", WeightUnit.KG, "CL"), uld("2425", WeightUnit.LB, "CR")).passed());
    }

    @Test
    void noseTailAndUnplacedUldsDoNotCount() {
        assertTrue(run(uld("1000", WeightUnit.KG, "CL"), uld("1000", WeightUnit.KG, "CR"),
                uld("3000", WeightUnit.KG, "A1"), uld("3000", WeightUnit.KG, "X"),
                uld("3000", WeightUnit.KG, null)).passed());
    }

    private CheckResult run(Uld... ulds) {
        return new LateralBalanceCheck().run(List.of(ulds), new Boeing747FreighterMainDeck(), destination, policy);
    }

    private Uld uld(String weight, WeightUnit unit, String position) {
        Position onDeck = position == null ? null : new Position(position);
        return new Uld(new UldCode("AKE16689R7"), new Weight(new BigDecimal(weight), unit), destination, onDeck);
    }
}
