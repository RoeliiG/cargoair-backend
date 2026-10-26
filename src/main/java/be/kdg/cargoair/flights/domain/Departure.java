package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.flights.domain.exceptions.DelayRequiredException;
import be.kdg.cargoair.flights.domain.exceptions.FlightStateException;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

// the departure of a flight: STD, its delays and the ATD once the aircraft left
public class Departure {

    @Getter
    private final Instant scheduled;
    private final Delays delays;
    @Getter
    private Instant actual;

    public Departure(Instant scheduled, List<Delay> delays, Instant actual) {
        if (scheduled == null) {
            throw new IllegalArgumentException("Scheduled departure must not be null");
        }
        this.scheduled = scheduled;
        this.delays = new Delays(delays);
        this.actual = actual;
    }

    public static Departure planned(Instant std) {
        return new Departure(std, List.of(), null);
    }

    public int delayMinutes() {
        return delays.totalMinutes();
    }

    // ETD
    public Instant estimated() {
        return scheduled.plus(Duration.ofMinutes(delayMinutes()));
    }

    public boolean hasHappened() {
        return actual != null;
    }

    public boolean hasDelay(DelayId id) {
        return delays.contains(id);
    }

    public List<Delay> getDelays() {
        return delays.asList();
    }

    public void addDelay(Delay delay) {
        checkNotDeparted();
        delays.add(delay);
    }

    public void changeDelay(DelayId id, int minutes, String description) {
        checkNotDeparted();
        delays.correct(id, minutes, description);
    }

    public void removeDelay(DelayId id) {
        checkNotDeparted();
        delays.remove(id);
    }

    public void record(Instant atd, Instant now, Duration tolerance) {
        if (hasHappened()) {
            throw new FlightStateException("The flight has already departed");
        }
        if (atd == null || atd.isAfter(now)) {
            throw new IllegalArgumentException("Actual departure must be given and not in the future");
        }
        // equal to ETD + tolerance is still fine, earlier than planned always is
        if (atd.isAfter(estimated().plus(tolerance))) {
            throw new DelayRequiredException("The departure is later than ETD + " + tolerance.toMinutes()
                    + " minutes: register a delay first");
        }
        actual = atd;
    }

    private void checkNotDeparted() {
        if (hasHappened()) {
            throw new FlightStateException("The flight has departed: departure delays can no longer change");
        }
    }
}
