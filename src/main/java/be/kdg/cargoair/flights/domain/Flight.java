package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.common.messages.EstimatedArrivalChangedEvent;
import be.kdg.cargoair.common.messages.EstimatedDepartureChangedEvent;
import be.kdg.cargoair.common.messages.FlightCreatedEvent;
import be.kdg.cargoair.common.messages.FlightDepartedEvent;
import be.kdg.cargoair.common.messages.FlightLandedEvent;
import be.kdg.cargoair.common.messages.FlightRemovedEvent;
import be.kdg.cargoair.common.messages.IntegrationMessage;
import be.kdg.cargoair.flights.domain.exceptions.DelayLimitException;
import be.kdg.cargoair.flights.domain.exceptions.DelayNotFoundException;
import be.kdg.cargoair.flights.domain.exceptions.FinalLoadNotReceivedException;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

// the times live in Departure and Arrival, the flight routes the delays, checks the flight-wide rules and records the events
@Getter
public class Flight {

    private final FlightId id;
    private final FlightKey key;
    private final Airport arrivalAirport;
    private final String aircraftRegistration;
    private final Departure departure;
    private final Arrival arrival;
    private boolean finalLoadReceived;
    // every event gets the next number, so load planning can ignore an older ETD that arrives late
    private long sequence;
    private final Long version;

    private final List<IntegrationMessage> domainEvents = new ArrayList<>();

    private Flight(FlightId id, FlightKey key, Airport arrivalAirport, String aircraftRegistration,
                   Departure departure, Arrival arrival, boolean finalLoadReceived, long sequence, Long version) {
        if (id == null || key == null || arrivalAirport == null || departure == null || arrival == null) {
            throw new IllegalArgumentException("Flight id, key, arrival airport, departure and arrival must not be null");
        }
        // written as in a telegram (SXBAA): anything else, like a line break, would break the telegram
        if (aircraftRegistration == null || !aircraftRegistration.matches("^[A-Z0-9]{1,20}$")) {
            throw new IllegalArgumentException("Aircraft registration must be 1 to 20 capital letters or digits: "
                    + aircraftRegistration);
        }
        if (arrivalAirport.equals(key.departureAirport())) {
            throw new IllegalArgumentException("Departure and arrival airport must differ: " + arrivalAirport.code());
        }
        if (!arrival.getScheduled().isAfter(departure.getScheduled())) {
            throw new IllegalArgumentException("STA must be after STD");
        }
        this.id = id;
        this.key = key;
        this.arrivalAirport = arrivalAirport;
        this.aircraftRegistration = aircraftRegistration;
        this.departure = departure;
        this.arrival = arrival;
        this.finalLoadReceived = finalLoadReceived;
        this.sequence = sequence;
        this.version = version;
    }

    public static Flight create(String flightNumber, Airport departureAirport, Airport arrivalAirport,
                                String aircraftRegistration, Instant std, Instant sta) {
        Departure departure = Departure.planned(std);
        Arrival arrival = Arrival.planned(sta);
        // the date in the key always comes from STD, so the two can never disagree
        FlightKey key = new FlightKey(flightNumber, LocalDate.ofInstant(departure.getScheduled(), ZoneOffset.UTC),
                departureAirport);

        Flight flight = new Flight(FlightId.create(), key, arrivalAirport, aircraftRegistration,
                departure, arrival, false, 0, null);
        flight.domainEvents.add(new FlightCreatedEvent(flight.id.uuid(), flight.nextSequence(), key.flightNumber(),
                key.scheduledDepartureDate(), departureAirport.code(), arrivalAirport.code(), aircraftRegistration,
                std, sta));
        return flight;
    }

    public static Flight restore(FlightId id, FlightKey key, Airport arrivalAirport, String aircraftRegistration,
                                 Departure departure, Arrival arrival, boolean finalLoadReceived, long sequence,
                                 Long version) {
        return new Flight(id, key, arrivalAirport, aircraftRegistration, departure, arrival, finalLoadReceived,
                sequence, version);
    }

    public FlightState state() {
        if (arrival.hasHappened()) {
            return FlightState.LANDED;
        }
        if (departure.hasHappened()) {
            return FlightState.DEPARTED;
        }
        return FlightState.SCHEDULED;
    }

    public Instant estimatedDeparture() {
        return departure.estimated();
    }

    public Instant estimatedArrival() {
        return arrival.estimated(departure);
    }

    public DelayId registerDelay(DelayKind kind, int minutes, DelayCode code, String description) {
        Delay delay = Delay.register(kind, code, minutes, description);
        checkTwelveHours(delay.getMinutes());

        if (kind == DelayKind.DEPARTURE) {
            departure.addDelay(delay);
        } else {
            arrival.addDelay(delay);
        }
        announceEstimates(kind);
        return delay.getId();
    }

    // kind and code stay the same, only the minutes and the description can be corrected
    public void changeDelay(DelayId delayId, int minutes, String description) {
        Delay delay = findDelay(delayId);
        int oldMinutes = delay.getMinutes();
        checkTwelveHours(minutes - oldMinutes);

        if (delay.getKind() == DelayKind.DEPARTURE) {
            departure.changeDelay(delayId, minutes, description);
        } else {
            arrival.changeDelay(delayId, minutes, description);
        }
        // a new description does not move any time, so there is nothing to announce
        if (minutes != oldMinutes) {
            announceEstimates(delay.getKind());
        }
    }

    public void removeDelay(DelayId delayId) {
        Delay delay = findDelay(delayId);

        if (delay.getKind() == DelayKind.DEPARTURE) {
            departure.removeDelay(delayId);
        } else {
            arrival.removeDelay(delayId);
        }
        announceEstimates(delay.getKind());
    }

    // now and the policy are passed in, so a policy change counts for every flight at once
    public void recordActualDeparture(Instant atd, Instant now, FlightPolicy policy) {
        if (!finalLoadReceived) {
            throw new FinalLoadNotReceivedException("The final load (CPM) has not been received yet");
        }
        departure.record(atd, now, policy.actualTimeTolerance());
        domainEvents.add(new FlightDepartedEvent(id.uuid(), nextSequence(), key.flightNumber(),
                key.scheduledDepartureDate(), key.departureAirport().code(), aircraftRegistration, atd));
    }

    public void recordActualArrival(Instant ata, Instant now, FlightPolicy policy) {
        arrival.record(ata, departure, now, policy.actualTimeTolerance());
        domainEvents.add(new FlightLandedEvent(id.uuid(), nextSequence(), key.flightNumber(),
                key.scheduledDepartureDate(), arrivalAirport.code(), aircraftRegistration, ata));
    }

    // false when the CPM was already received, so the duplicate can be logged
    public boolean receiveFinalLoad() {
        if (finalLoadReceived) {
            return false;
        }
        finalLoadReceived = true;
        return true;
    }

    public void remove() {
        domainEvents.add(new FlightRemovedEvent(id.uuid(), nextSequence(), key.flightNumber(),
                key.scheduledDepartureDate(), key.departureAirport().code()));
    }

    public List<IntegrationMessage> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }

    // ETA - STA may not become more than 12 hours, departure and arrival delays together
    private void checkTwelveHours(int extraMinutes) {
        if (arrival.heldUpMinutes(departure) + extraMinutes > Delay.MAX_MINUTES) {
            throw new DelayLimitException("The flight would be held up more than 12 hours: re-schedule it instead");
        }
    }

    private Delay findDelay(DelayId delayId) {
        List<Delay> delays = new ArrayList<>(departure.getDelays());
        delays.addAll(arrival.getDelays());
        for (Delay delay : delays) {
            if (delay.getId().equals(delayId)) {
                return delay;
            }
        }
        throw new DelayNotFoundException("Delay " + delayId.uuid() + " not found");
    }

    // a departure delay moves the ETD and the ETA, an arrival delay only the ETA
    private void announceEstimates(DelayKind kind) {
        if (kind == DelayKind.DEPARTURE) {
            domainEvents.add(new EstimatedDepartureChangedEvent(id.uuid(), nextSequence(), key.flightNumber(),
                    key.scheduledDepartureDate(), key.departureAirport().code(), aircraftRegistration,
                    estimatedDeparture()));
        }
        domainEvents.add(new EstimatedArrivalChangedEvent(id.uuid(), nextSequence(), key.flightNumber(),
                key.scheduledDepartureDate(), arrivalAirport.code(), aircraftRegistration, estimatedArrival()));
    }

    private long nextSequence() {
        sequence++;
        return sequence;
    }
}
