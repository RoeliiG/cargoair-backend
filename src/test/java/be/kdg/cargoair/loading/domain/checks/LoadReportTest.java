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

class LoadReportTest {

    @Test
    void runsAllChecks() {
        LoadReport report = report(CheckKind.HARD);

        assertEquals(3, report.results().size());
    }

    @Test
    void hardOffloadingFailureBlocksTheFinalLoad() {
        LoadReport report = report(CheckKind.HARD, uld("ATH", "X"), uld("FRA", "UL"), uld("ATH", "UR"));

        assertFalse(report.hardChecksPass());
        assertEquals(List.of(), report.warnings());
    }

    @Test
    void softOffloadingFailureIsOnlyAWarning() {
        LoadReport report = report(CheckKind.SOFT, uld("ATH", "X"), uld("FRA", "UL"), uld("ATH", "UR"),
                uld("ATH", null));

        assertTrue(report.hardChecksPass());
        assertEquals(List.of(OffloadingCheck.NAME, NotAllCargoLoadedCheck.NAME), report.warnings());
    }

    private LoadReport report(CheckKind offloadingKind, Uld... ulds) {
        LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
                BigDecimal.TEN, offloadingKind);
        return LoadReport.of(List.of(ulds), new Boeing747FreighterMainDeck(), new Airport("ATH"), policy);
    }

    private Uld uld(String destination, String position) {
        Position onDeck = position == null ? null : new Position(position);
        return new Uld(new UldCode("AKE16689R7"), new Weight(new BigDecimal("1000"), WeightUnit.KG),
                new Airport(destination), onDeck);
    }
}
