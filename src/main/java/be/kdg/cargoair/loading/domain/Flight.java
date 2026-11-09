package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.common.messages.IntegrationMessage;
import be.kdg.cargoair.common.messages.LoadDeclaredFinalEvent;
import be.kdg.cargoair.common.messages.PlacedUld;
import be.kdg.cargoair.loading.domain.checks.LoadReport;
import be.kdg.cargoair.loading.domain.checks.OffloadingCheck;
import be.kdg.cargoair.loading.domain.deck.Boeing747FreighterMainDeck;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;
import be.kdg.cargoair.loading.domain.deck.Position;
import be.kdg.cargoair.loading.domain.exceptions.FinalLoadRefusedException;
import be.kdg.cargoair.loading.domain.exceptions.LoadStateException;
import be.kdg.cargoair.loading.domain.exceptions.PositionNotAvailableException;
import be.kdg.cargoair.loading.domain.exceptions.UldNotFoundException;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
    // shortcut: the airline flies only the 747 for now, another type means storing it with the flight
    private final FloorPlan floorPlan = new Boeing747FreighterMainDeck();

    private final List<IntegrationMessage> domainEvents = new ArrayList<>();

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

    public LoadingWindow window(LoadPolicy policy) {
        return LoadingWindow.of(scheduledDeparture, estimatedDeparture, policy);
    }

    // also used to move a uld that already has a position
    public void givePosition(UldCode code, Position position, Instant now, LoadPolicy policy) {
        checkLoadCanChange(now, policy);
        Uld uld = getUld(code);
        if (!floorPlan.positions().contains(position)) {
            throw new PositionNotAvailableException("Position " + position.code() + " is not on the floor plan");
        }
        Uld onPosition = findUldOn(position);
        if (onPosition != null && !onPosition.equals(uld)) {
            throw new PositionNotAvailableException("Position " + position.code() + " already holds "
                    + onPosition.code().code());
        }
        replace(uld, new Uld(uld.code(), uld.weight(), uld.destination(), position));
    }

    public void takeOffDeck(UldCode code, Instant now, LoadPolicy policy) {
        checkLoadCanChange(now, policy);
        Uld uld = getUld(code);
        replace(uld, new Uld(uld.code(), uld.weight(), uld.destination(), null));
    }

    // the planner can always look at the report, also outside the window
    public LoadReport report(LoadPolicy policy) {
        return LoadReport.of(getUlds(), floorPlan, destination, policy);
    }

    // the deck view shows which uld is in the way of which
    public Map<Uld, List<Uld>> blockedUlds() {
        return new OffloadingCheck().blocked(getUlds(), floorPlan, destination);
    }

    public LoadReport check(Instant now, LoadPolicy policy) {
        // a flight can leave early, then the window is still open
        if (departed) {
            throw new LoadStateException("Flight " + key.flightNumber() + " has departed");
        }
        if (!window(policy).isOpenAt(now)) {
            throw new LoadStateException("The loading window of flight " + key.flightNumber() + " is closed");
        }
        return report(policy);
    }

    // the checks run again with the current policy, every soft warning must be confirmed by its name
    public void declareFinal(List<String> confirmedWarnings, Instant now, LoadPolicy policy) {
        checkLoadCanChange(now, policy);
        LoadReport report = report(policy);
        if (!report.hardChecksPass()) {
            throw new FinalLoadRefusedException("A hard check fails, the load cannot be final");
        }
        for (String warning : report.warnings()) {
            if (!confirmedWarnings.contains(warning)) {
                throw new FinalLoadRefusedException("Warning not confirmed: " + warning);
            }
        }
        loadFinal = true;
        domainEvents.add(new LoadDeclaredFinalEvent(id.uuid(), key.flightNumber(), key.scheduledDepartureDate(),
                key.departureAirport().code(), placedUlds()));
    }

    public List<Uld> getUlds() {
        return List.copyOf(ulds);
    }

    public List<IntegrationMessage> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    // the CPM only lists the ulds that have a position
    private List<PlacedUld> placedUlds() {
        List<PlacedUld> placed = new ArrayList<>();
        for (Uld uld : ulds) {
            if (uld.isPlaced()) {
                placed.add(new PlacedUld(uld.code().code(), uld.position().code(), uld.weight().value(),
                        uld.weight().unit().name(), uld.destination().code()));
            }
        }
        return placed;
    }

    private void checkLoadCanChange(Instant now, LoadPolicy policy) {
        if (departed) {
            throw new LoadStateException("Flight " + key.flightNumber() + " has departed");
        }
        if (loadFinal) {
            throw new LoadStateException("The load of flight " + key.flightNumber() + " is final");
        }
        if (!window(policy).isOpenAt(now)) {
            throw new LoadStateException("The loading window of flight " + key.flightNumber() + " is closed");
        }
    }

    private Uld getUld(UldCode code) {
        Uld uld = findUld(code);
        if (uld == null) {
            throw new UldNotFoundException("ULD " + code.code() + " is not booked on flight " + key.flightNumber());
        }
        return uld;
    }

    private Uld findUldOn(Position position) {
        for (Uld uld : ulds) {
            if (position.equals(uld.position())) {
                return uld;
            }
        }
        return null;
    }

    private void replace(Uld oldUld, Uld newUld) {
        ulds.set(ulds.indexOf(oldUld), newUld);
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
