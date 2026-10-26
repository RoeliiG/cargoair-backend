package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.flights.domain.exceptions.DelayRequiredException;
import be.kdg.cargoair.flights.domain.exceptions.FlightStateException;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

// the arrival of a flight: STA, its delays and the ATA once the aircraft landed
public class Arrival {

    @Getter
    private final Instant scheduled;
    private final Delays delays;
    @Getter
    private Instant actual;

    public Arrival(Instant scheduled, List<Delay> delays, Instant actual) {
        if (scheduled == null) {
            throw new IllegalArgumentException("Scheduled arrival must not be null");
        }
        this.scheduled = scheduled;
        this.delays = new Delays(delays);
        this.actual = actual;
    }

    public static Arrival planned(Instant sta) {
        return new Arrival(sta, List.of(), null);
    }

    // a departure delay also moves the arrival, so the departure is needed here
    public int heldUpMinutes(Departure departure) {
        return departure.delayMinutes() + delays.totalMinutes();
    }

    // ETA
    public Instant estimated(Departure departure) {
        return scheduled.plus(Duration.ofMinutes(heldUpMinutes(departure)));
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
        checkNotLanded();
        delays.add(delay);
    }

    public void changeDelay(DelayId id, int minutes, String description) {
        checkNotLanded();
        delays.correct(id, minutes, description);
    }

    public void removeDelay(DelayId id) {
        checkNotLanded();
        delays.remove(id);
    }

    public void record(Instant ata, Departure departure, Instant now, Duration tolerance) {
        if (!departure.hasHappened()) {
            throw new FlightStateException("The flight has not departed yet");
        }
        if (hasHappened()) {
            throw new FlightStateException("The flight has already landed");
        }
        if (ata == null || ata.isAfter(now)) {
            throw new IllegalArgumentException("Actual arrival must be given and not in the future");
        }
        if (!ata.isAfter(departure.getActual())) {
            throw new IllegalArgumentException("Actual arrival must be after the actual departure");
        }
        if (ata.isAfter(estimated(departure).plus(tolerance))) {
            throw new DelayRequiredException("The arrival is later than ETA + " + tolerance.toMinutes()
                    + " minutes: register a delay first");
        }
        actual = ata;
    }

    private void checkNotLanded() {
        if (hasHappened()) {
            throw new FlightStateException("The flight has landed: arrival delays can no longer change");
        }
    }
}
