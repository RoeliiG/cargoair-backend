package be.kdg.cargoair.flights.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Period;

// settings the admin can change, read again every time a rule needs them
public record FlightPolicy(Duration actualTimeTolerance, Period retention) {

    public FlightPolicy {
        if (actualTimeTolerance == null || actualTimeTolerance.isNegative()) {
            throw new IllegalArgumentException("Actual time tolerance must be 0 minutes or more");
        }
        if (retention == null || retention.getDays() < 1) {
            throw new IllegalArgumentException("Retention must be at least 1 day");
        }
    }

    // flights scheduled on or before this date are removed
    public LocalDate removalCutoff(LocalDate today) {
        return today.minus(retention);
    }
}
