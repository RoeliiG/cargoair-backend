package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.flights.domain.exceptions.DelayRequiredException;
import be.kdg.cargoair.flights.domain.exceptions.FlightStateException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArrivalTest {

    private final Instant std = Instant.parse("2027-01-09T08:00:00Z");
    private final Instant sta = Instant.parse("2027-01-09T16:00:00Z");
    private final Instant now = Instant.parse("2027-01-09T20:00:00Z");
    private final Duration tolerance = Duration.ofMinutes(5);

    private Delay delay(DelayKind kind, int minutes) {
        return Delay.register(kind, DelayCode.WEATHER_DESTINATION, minutes, "fog at the destination");
    }

    private Departure departedAt(Instant atd) {
        Departure departure = Departure.planned(std);
        departure.record(atd, now, tolerance);
        return departure;
    }

    @Test
    void etaIsStaPlusDepartureAndArrivalDelays() {
        Departure departure = Departure.planned(std);
        Arrival arrival = Arrival.planned(sta);

        departure.addDelay(delay(DelayKind.DEPARTURE, 30));
        arrival.addDelay(delay(DelayKind.ARRIVAL, 15));

        assertEquals(Instant.parse("2027-01-09T08:30:00Z"), departure.estimated());
        assertEquals(Instant.parse("2027-01-09T16:45:00Z"), arrival.estimated(departure));
        assertEquals(45, arrival.heldUpMinutes(departure));
    }

    @Test
    void arrivalDelayIsAllowedAfterDeparture() {
        Departure departure = departedAt(Instant.parse("2027-01-09T08:00:00Z"));
        Arrival arrival = Arrival.planned(sta);

        arrival.addDelay(delay(DelayKind.ARRIVAL, 20));

        assertEquals(Instant.parse("2027-01-09T16:20:00Z"), arrival.estimated(departure));
    }

    @Test
    void arrivalDelayChangesAreRefusedOnceLanded() {
        Departure departure = departedAt(Instant.parse("2027-01-09T08:00:00Z"));
        Arrival arrival = Arrival.planned(sta);
        arrival.record(Instant.parse("2027-01-09T16:00:00Z"), departure, now, tolerance);

        assertThrows(FlightStateException.class, () -> arrival.addDelay(delay(DelayKind.ARRIVAL, 10)));
    }

    @Test
    void arrivalWithinTheToleranceOfTheEtaIsRecorded() {
        Departure departure = departedAt(Instant.parse("2027-01-09T08:00:00Z"));
        Arrival arrival = Arrival.planned(sta);
        arrival.addDelay(delay(DelayKind.ARRIVAL, 30));

        arrival.record(Instant.parse("2027-01-09T16:35:00Z"), departure, now, tolerance);

        assertTrue(arrival.hasHappened());
    }

    @Test
    void arrivalOverTheToleranceNeedsADelay() {
        Departure departure = departedAt(Instant.parse("2027-01-09T08:00:00Z"));
        Arrival arrival = Arrival.planned(sta);

        assertThrows(DelayRequiredException.class,
                () -> arrival.record(Instant.parse("2027-01-09T16:06:00Z"), departure, now, tolerance));
    }

    @Test
    void arrivalOfAFlightThatHasNotDepartedIsRefused() {
        Arrival arrival = Arrival.planned(sta);

        assertThrows(FlightStateException.class,
                () -> arrival.record(Instant.parse("2027-01-09T16:00:00Z"), Departure.planned(std), now, tolerance));
    }

    @Test
    void arrivalBeforeTheDepartureIsRefused() {
        Departure departure = departedAt(Instant.parse("2027-01-09T08:00:00Z"));
        Arrival arrival = Arrival.planned(sta);

        assertThrows(IllegalArgumentException.class,
                () -> arrival.record(Instant.parse("2027-01-09T07:59:00Z"), departure, now, tolerance));
    }
}
