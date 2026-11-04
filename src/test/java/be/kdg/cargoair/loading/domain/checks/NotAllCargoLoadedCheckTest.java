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

class NotAllCargoLoadedCheckTest {

    @Test
    void everyUldOnTheDeckPasses() {
        assertTrue(run(uld("AKE10001R7", "CL"), uld("AKE10002R7", "CR")).passed());
    }

    @Test
    void uldWithoutPositionIsASoftWarning() {
        CheckResult result = run(uld("AKE10001R7", "CL"), uld("AKE10002R7", null));

        assertFalse(result.passed());
        assertEquals(CheckKind.SOFT, result.kind());
        assertEquals("Without a position: AKE10002R7", result.reason());
    }

    private CheckResult run(Uld... ulds) {
        LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
                BigDecimal.TEN, CheckKind.HARD);
        return new NotAllCargoLoadedCheck().run(List.of(ulds), new Boeing747FreighterMainDeck(),
                new Airport("JFK"), policy);
    }

    private Uld uld(String code, String position) {
        Position onDeck = position == null ? null : new Position(position);
        return new Uld(new UldCode(code), new Weight(new BigDecimal("1000"), WeightUnit.KG),
                new Airport("JFK"), onDeck);
    }
}
