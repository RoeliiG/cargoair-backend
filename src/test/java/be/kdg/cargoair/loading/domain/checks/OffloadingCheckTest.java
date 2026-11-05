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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// the six examples of a flight to ATH from the assignment
class OffloadingCheckTest {

    private static final String ATH = "ATH";
    private static final String FRA = "FRA";

    @Test
    void sidePositionsAreBlockedByOtherCargoOnTheirRoute() {
        CheckResult result = run(CheckKind.HARD,
                uld("AKE10001R7", ATH, "ML"), uld("AKE10002R7", ATH, "MR"),
                uld("AKE10003R7", FRA, "PL"), uld("AKE10004R7", FRA, "RL"));

        assertFalse(result.passed());
        assertEquals("AKE10001R7 on ML is blocked by AKE10003R7 on PL, AKE10004R7 on RL; "
                + "AKE10002R7 on MR is blocked by AKE10004R7 on RL", result.reason());
    }

    @Test
    void cargoBehindTheDoorMovesForwardAndOurCargoGoesOutFirst() {
        assertTrue(run(CheckKind.HARD,
                uld("AKE10001R7", ATH, "RR"), uld("AKE10002R7", ATH, "UR"),
                uld("AKE10003R7", FRA, "UL")).passed());
    }

    @Test
    void noseNeedsBothPositionsOfRowC() {
        CheckResult result = run(CheckKind.HARD, uld("AKE10001R7", ATH, "B1"), uld("AKE10002R7", FRA, "CR"));

        assertFalse(result.passed());
        assertEquals("AKE10001R7 on B1 is blocked by AKE10002R7 on CR", result.reason());
    }

    @Test
    void noseChoosesTheClearSide() {
        assertTrue(run(CheckKind.HARD, uld("AKE10001R7", ATH, "B1"), uld("AKE10002R7", FRA, "DL")).passed());
    }

    @Test
    void tailNeedsBothPositionsOfRowU() {
        assertFalse(run(CheckKind.HARD, uld("AKE10001R7", ATH, "X"), uld("AKE10002R7", FRA, "UL")).passed());
    }

    @Test
    void tailChoosesTheClearSide() {
        assertTrue(run(CheckKind.HARD, uld("AKE10001R7", ATH, "X"), uld("AKE10002R7", FRA, "TR")).passed());
    }

    @Test
    void policyCanMakeTheCheckSoft() {
        CheckResult result = run(CheckKind.SOFT, uld("AKE10001R7", ATH, "X"), uld("AKE10002R7", FRA, "UL"));

        assertFalse(result.passed());
        assertEquals(CheckKind.SOFT, result.kind());
    }

    @Test
    void blockedGivesEachBlockedUldWithTheUldsInItsWay() {
        Uld ml = uld("AKE10001R7", ATH, "ML");
        Uld mr = uld("AKE10002R7", ATH, "MR");
        Uld pl = uld("AKE10003R7", FRA, "PL");
        Uld rl = uld("AKE10004R7", FRA, "RL");

        Map<Uld, List<Uld>> blocked = new OffloadingCheck().blocked(List.of(ml, mr, pl, rl),
                new Boeing747FreighterMainDeck(), new Airport(ATH));

        assertEquals(Map.of(ml, List.of(pl, rl), mr, List.of(rl)), blocked);
    }

    private CheckResult run(CheckKind offloadingKind, Uld... ulds) {
        LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
                BigDecimal.TEN, offloadingKind);
        return new OffloadingCheck().run(List.of(ulds), new Boeing747FreighterMainDeck(), new Airport(ATH), policy);
    }

    private Uld uld(String code, String destination, String position) {
        return new Uld(new UldCode(code), new Weight(new BigDecimal("1000"), WeightUnit.KG),
                new Airport(destination), new Position(position));
    }
}
