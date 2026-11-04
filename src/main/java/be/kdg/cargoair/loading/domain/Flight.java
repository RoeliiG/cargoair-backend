package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.exceptions.LoadStateException;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

// load planning's own copy of a flight, kept up to date by the flight events
@Getter
public class Flight {

    private final FlightId id;
    private final FlightKey key;
    private final Airport destination;
    private final Instant scheduledDeparture;
    private Instant estimatedDeparture;
    // the sequence of the newest flight event we used, older events that arrive late are ignored
    private long lastAppliedSequence;
    private boolean departed;
    private boolean loadFinal;
    private final List<Uld> ulds;
    private final Long version;

    private Flight(FlightId id, FlightKey key, Airport destination, Instant scheduledDeparture,
                   Instant estimatedDeparture, long lastAppliedSequence, boolean departed, boolean loadFinal,
                   List<Uld> ulds, Long version) {
        if (id == null || key == null || destination == null || scheduledDeparture == null
                || estimatedDeparture == null || ulds == null) {
            throw new IllegalArgumentException("Flight id, key, destination, STD, ETD and ulds must not be null");
        }
        this.id = id;
        this.key = key;
        this.destination = destination;
        this.scheduledDeparture = scheduledDeparture;
        this.estimatedDeparture = estimatedDeparture;
        this.lastAppliedSequence = lastAppliedSequence;
        this.departed = departed;
        this.loadFinal = loadFinal;
        this.ulds = new ArrayList<>(ulds);
        this.version = version;
    }

    // from the FLM, there is no delay yet so ETD = STD
    public static Flight announce(FlightId id, long sequence, FlightKey key, Airport destination, Instant std) {
        return new Flight(id, key, destination, std, std, sequence, false, false, List.of(), null);
    }

    public static Flight restore(FlightId id, FlightKey key, Airport destination, Instant scheduledDeparture,
                                 Instant estimatedDeparture, long lastAppliedSequence, boolean departed,
                                 boolean loadFinal, List<Uld> ulds, Long version) {
        return new Flight(id, key, destination, scheduledDeparture, estimatedDeparture, lastAppliedSequence,
                departed, loadFinal, ulds, version);
    }

    // false when the estimate is older than one we already have, so it can be logged
    public boolean estimateDeparture(Instant etd, long sequence) {
        if (sequence <= lastAppliedSequence) {
            return false;
        }
        estimatedDeparture = etd;
        lastAppliedSequence = sequence;
        return true;
    }

    public void markDeparted(long sequence) {
        departed = true;
        lastAppliedSequence = Math.max(lastAppliedSequence, sequence);
    }

    // false when the code is already booked on this flight, so the duplicate can be logged
    public boolean book(UldCode code, Weight weight, Airport uldDestination) {
        if (departed) {
            throw new LoadStateException("Flight " + key.flightNumber() + " has departed, no more bookings");
        }
        if (findUld(code) != null) {
            return false;
        }
        // after the final load a booking is still accepted, it just stays behind
        ulds.add(new Uld(code, weight, uldDestination, null));
        return true;
    }

    public List<Uld> getUlds() {
        return List.copyOf(ulds);
    }

    private Uld findUld(UldCode code) {
        for (Uld uld : ulds) {
            if (uld.code().equals(code)) {
                return uld;
            }
        }
        return null;
    }
}
