package be.kdg.cargoair.loading.adapter.out.persistence;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.Weight;
import be.kdg.cargoair.loading.domain.WeightUnit;
import be.kdg.cargoair.loading.domain.checks.CheckKind;
import be.kdg.cargoair.loading.domain.deck.Position;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

// not @Transactional: every save must really reach the database, otherwise the stale save is never noticed
@SpringBootTest
class LoadingFlightPersistenceAdapterTest {

    private final Instant std = Instant.parse("2030-01-09T10:00:00Z");
    private final LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
            BigDecimal.TEN, CheckKind.HARD);

    @Autowired
    private LoadingFlightPersistenceAdapter adapter;

    private Flight flight;

    @BeforeEach
    void saveFlight() {
        // a new flight number every run, so a run that stopped before the cleanup does not block the next one
        FlightKey key = new FlightKey("HJ" + (1000 + new Random().nextInt(9000)), LocalDate.of(2030, 1, 9),
                new Airport("BRU"));
        flight = Flight.announce(FlightId.of(UUID.randomUUID()), 1, key, new Airport("JFK"), std);
        adapter.update(flight);
    }

    @AfterEach
    void removeFlight() {
        adapter.delete(flight);
    }

    @Test
    void uldsComeBackWithAndWithoutPosition() {
        Flight loaded = adapter.loadById(flight.getId()).orElseThrow();
        loaded.book(new UldCode("AKE10001R7"), new Weight(new BigDecimal("1200.5"), WeightUnit.LB), new Airport("JFK"));
        loaded.book(new UldCode("AKE10002R7"), new Weight(new BigDecimal("900"), WeightUnit.KG), new Airport("JFK"));
        loaded.givePosition(new UldCode("AKE10001R7"), new Position("CL"), std.minusSeconds(3600), policy);
        adapter.update(loaded);

        Flight reloaded = adapter.loadByKey(flight.getKey()).orElseThrow();

        assertEquals(2, reloaded.getUlds().size());
        Uld placed = uld(reloaded, "AKE10001R7");
        assertEquals(new Position("CL"), placed.position());
        assertEquals(new Weight(new BigDecimal("1200.5"), WeightUnit.LB), placed.weight());
        assertNull(uld(reloaded, "AKE10002R7").position());
    }

    // the database gives no order back, so look the uld up by its code
    private Uld uld(Flight flight, String code) {
        for (Uld uld : flight.getUlds()) {
            if (uld.code().code().equals(code)) {
                return uld;
            }
        }
        throw new AssertionError("ULD " + code + " not found");
    }

    @Test
    void savingAnOutdatedCopyFails() {
        Flight first = adapter.loadById(flight.getId()).orElseThrow();
        Flight second = adapter.loadById(flight.getId()).orElseThrow();

        first.book(new UldCode("AKE10001R7"), new Weight(new BigDecimal("900"), WeightUnit.KG), new Airport("JFK"));
        adapter.update(first);
        second.book(new UldCode("AKE10002R7"), new Weight(new BigDecimal("900"), WeightUnit.KG), new Airport("JFK"));

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> adapter.update(second));
    }
}
