package be.kdg.cargoair.flights.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlightPolicyTest {

    @Test
    void flightsScheduledSevenDaysAgoAreDueForRemoval() {
        FlightPolicy policy = new FlightPolicy(Duration.ofMinutes(5), Period.ofDays(7));

        assertEquals(LocalDate.of(2027, 1, 2), policy.removalCutoff(LocalDate.of(2027, 1, 9)));
    }
}
