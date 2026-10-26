package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.flights.domain.exceptions.DelayRequiredException;
import be.kdg.cargoair.flights.domain.exceptions.FlightStateException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DepartureTest {

    private final Instant std = Instant.parse("2027-01-09T08:00:00Z");
    private final Instant now = Instant.parse("2027-01-09T12:00:00Z");
    private final Duration tolerance = Duration.ofMinutes(5);

    private Delay delay(int minutes) {
        return Delay.register(DelayKind.DEPARTURE, DelayCode.AIRCRAFT_ROTATION, minutes, "late inbound aircraft");
    }

    @Test
    void etdIsStdWithoutDelays() {
        Departure departure = Departure.planned(std);

        assertEquals(std, departure.estimated());
    }

    @Test
    void etdIsStdPlusAllDelays() {
        Departure departure = Departure.planned(std);

        departure.addDelay(delay(30));
        departure.addDelay(delay(15));

        assertEquals(Instant.parse("2027-01-09T08:45:00Z"), departure.estimated());
    }

    @Test
    void correctedAndRemovedDelaysChangeTheEtd() {
        Departure departure = Departure.planned(std);
        Delay delay = delay(30);
        departure.addDelay(delay);

        departure.changeDelay(delay.getId(), 50, "still waiting");

        assertEquals(Instant.parse("2027-01-09T08:50:00Z"), departure.estimated());

        departure.removeDelay(delay.getId());

        assertEquals(std, departure.estimated());
    }

    @Test
    void delayChangesAreRefusedOnceDeparted() {
        Departure departure = Departure.planned(std);
        Delay delay = delay(30);
        departure.addDelay(delay);
        departure.record(Instant.parse("2027-01-09T08:31:00Z"), now, tolerance);

        assertThrows(FlightStateException.class, () -> departure.addDelay(delay(10)));
        assertThrows(FlightStateException.class, () -> departure.changeDelay(delay.getId(), 40, "more"));
        assertThrows(FlightStateException.class, () -> departure.removeDelay(delay.getId()));
    }

    @Test
    void departureExactlyAtTheToleranceIsRecorded() {
        Departure departure = Departure.planned(std);

        departure.record(Instant.parse("2027-01-09T08:05:00Z"), now, tolerance);

        assertTrue(departure.hasHappened());
    }

    @Test
    void departureOneMinuteOverTheToleranceNeedsADelay() {
        Departure departure = Departure.planned(std);

        assertThrows(DelayRequiredException.class,
                () -> departure.record(Instant.parse("2027-01-09T08:06:00Z"), now, tolerance));
    }

    @Test
    void earlierDepartureIsRecorded() {
        Departure departure = Departure.planned(std);

        departure.record(Instant.parse("2027-01-09T07:50:00Z"), now, tolerance);

        assertEquals(Instant.parse("2027-01-09T07:50:00Z"), departure.getActual());
    }

    @Test
    void departureInTheFutureIsRefused() {
        Departure departure = Departure.planned(std);

        assertThrows(IllegalArgumentException.class,
                () -> departure.record(Instant.parse("2027-01-09T08:02:00Z"), Instant.parse("2027-01-09T08:01:00Z"), tolerance));
    }

    @Test
    void secondDepartureIsRefused() {
        Departure departure = Departure.planned(std);
        departure.record(Instant.parse("2027-01-09T08:00:00Z"), now, tolerance);

        assertThrows(FlightStateException.class,
                () -> departure.record(Instant.parse("2027-01-09T08:01:00Z"), now, tolerance));
    }
}
