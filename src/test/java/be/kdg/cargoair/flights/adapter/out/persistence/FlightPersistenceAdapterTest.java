package be.kdg.cargoair.flights.adapter.out.persistence;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.flights.domain.DelayCode;
import be.kdg.cargoair.flights.domain.DelayKind;
import be.kdg.cargoair.flights.domain.Flight;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// not @Transactional: every save must really reach the database, otherwise the stale save is never noticed
@SpringBootTest
class FlightPersistenceAdapterTest {

    @Autowired
    private FlightPersistenceAdapter adapter;

    private Flight flight;

    @BeforeEach
    void saveFlight() {
        // a new flight number every run, so a run that stopped before the cleanup does not block the next one
        flight = Flight.create("HJ" + (1000 + new Random().nextInt(9000)), new Airport("BRU"), new Airport("JFK"), "SXBAA",
                Instant.parse("2030-01-09T10:00:00Z"), Instant.parse("2030-01-09T18:00:00Z"));
        adapter.update(flight);
    }

    @AfterEach
    void removeFlight() {
        adapter.delete(flight);
    }

    @Test
    void delaysComeBackInTheRightPart() {
        Flight loaded = adapter.loadById(flight.getId()).orElseThrow();
        loaded.registerDelay(DelayKind.DEPARTURE, 30, DelayCode.LATE_CARGO_ACCEPTANCE, "Cargo came late");
        loaded.registerDelay(DelayKind.ARRIVAL, 15, DelayCode.LATE_CARGO_POSITIONING, "Busy airport");
        adapter.update(loaded);

        Flight reloaded = adapter.loadById(flight.getId()).orElseThrow();

        assertEquals(1, reloaded.getDeparture().getDelays().size());
        assertEquals(30, reloaded.getDeparture().getDelays().getFirst().getMinutes());
        assertEquals(1, reloaded.getArrival().getDelays().size());
        assertEquals(15, reloaded.getArrival().getDelays().getFirst().getMinutes());
        assertEquals(Instant.parse("2030-01-09T18:45:00Z"), reloaded.estimatedArrival());
        assertEquals(loaded.getSequence(), reloaded.getSequence());
    }

    @Test
    void savingAnOutdatedCopyFails() {
        Flight first = adapter.loadById(flight.getId()).orElseThrow();
        Flight second = adapter.loadById(flight.getId()).orElseThrow();

        first.registerDelay(DelayKind.DEPARTURE, 30, DelayCode.LATE_CARGO_ACCEPTANCE, "Cargo came late");
        adapter.update(first);
        second.registerDelay(DelayKind.ARRIVAL, 15, DelayCode.LATE_CARGO_POSITIONING, "Busy airport");

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> adapter.update(second));
    }

    // these are the flights the retention job removes
    @Test
    void flightOnTheCutoffDateExpiresAndOneAfterItDoesNot() {
        LocalDate flightDate = LocalDate.of(2030, 1, 9);

        assertTrue(contains(adapter.loadScheduledOnOrBefore(flightDate)));
        assertFalse(contains(adapter.loadScheduledOnOrBefore(flightDate.minusDays(1))));
    }

    private boolean contains(List<Flight> flights) {
        return flights.stream().anyMatch(found -> found.getId().equals(flight.getId()));
    }
}
