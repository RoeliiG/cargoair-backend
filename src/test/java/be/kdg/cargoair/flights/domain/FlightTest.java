package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.messages.EstimatedArrivalChangedEvent;
import be.kdg.cargoair.common.messages.EstimatedDepartureChangedEvent;
import be.kdg.cargoair.common.messages.FlightCreatedEvent;
import be.kdg.cargoair.common.messages.FlightDepartedEvent;
import be.kdg.cargoair.common.messages.FlightLandedEvent;
import be.kdg.cargoair.common.messages.FlightRemovedEvent;
import be.kdg.cargoair.common.messages.IntegrationMessage;
import be.kdg.cargoair.flights.domain.exceptions.DelayLimitException;
import be.kdg.cargoair.flights.domain.exceptions.DelayRequiredException;
import be.kdg.cargoair.flights.domain.exceptions.FinalLoadNotReceivedException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightTest {

    // late in the evening, so the date of the key must come from STD in UTC
    private final Instant std = Instant.parse("2027-01-09T23:30:00Z");
    private final Instant sta = Instant.parse("2027-01-10T07:30:00Z");
    private final Instant now = Instant.parse("2027-01-10T12:00:00Z");
    private final FlightPolicy policy = new FlightPolicy(Duration.ofMinutes(5), Period.ofDays(7));

    private Flight newFlight() {
        Flight flight = Flight.create("HJ221", new Airport("BRU"), new Airport("JFK"), "SXBAA", std, sta);
        flight.clearDomainEvents();
        return flight;
    }

    private DelayId registerDelay(Flight flight, DelayKind kind, int minutes) {
        return flight.registerDelay(kind, minutes, DelayCode.AIRCRAFT_ROTATION, "aircraft came in late");
    }

    @Test
    void registrationThatWouldBreakTheTelegramIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Flight.create("HJ221", new Airport("BRU"),
                new Airport("JFK"), "SXBAA\nAD", std, sta));
        assertThrows(IllegalArgumentException.class, () -> Flight.create("HJ221", new Airport("BRU"),
                new Airport("JFK"), "sx-baa", std, sta));
    }

    @Test
    void createBuildsTheKeyFromStdAndAnnouncesTheFlight() {
        Flight flight = Flight.create("HJ221", new Airport("BRU"), new Airport("JFK"), "SXBAA", std, sta);

        assertEquals(LocalDate.of(2027, 1, 9), flight.getKey().scheduledDepartureDate());
        assertEquals(FlightState.SCHEDULED, flight.state());
        assertEquals(std, flight.estimatedDeparture());
        assertEquals(sta, flight.estimatedArrival());

        FlightCreatedEvent event = assertInstanceOf(FlightCreatedEvent.class, flight.getDomainEvents().getFirst());
        assertEquals(1, event.sequence());
        assertEquals(flight.getId().uuid(), event.flightId());
    }

    @Test
    void staBeforeStdIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Flight.create("HJ221", new Airport("BRU"),
                new Airport("JFK"), "SXBAA", sta, std));
    }

    @Test
    void departureDelayMovesBothEstimatesAndAnnouncesBoth() {
        Flight flight = newFlight();

        registerDelay(flight, DelayKind.DEPARTURE, 30);

        assertEquals(std.plus(Duration.ofMinutes(30)), flight.estimatedDeparture());
        assertEquals(sta.plus(Duration.ofMinutes(30)), flight.estimatedArrival());
        assertEquals(1, flight.getDeparture().getDelays().size());

        List<IntegrationMessage> events = flight.getDomainEvents();
        assertEquals(2, events.size());
        EstimatedDepartureChangedEvent etd = assertInstanceOf(EstimatedDepartureChangedEvent.class, events.get(0));
        EstimatedArrivalChangedEvent eta = assertInstanceOf(EstimatedArrivalChangedEvent.class, events.get(1));
        assertEquals(2, etd.sequence());
        assertEquals(3, eta.sequence());
        assertEquals(flight.estimatedArrival(), eta.eta());
    }

    @Test
    void arrivalDelayOnlyMovesAndAnnouncesTheArrival() {
        Flight flight = newFlight();
        registerDelay(flight, DelayKind.DEPARTURE, 30);
        flight.clearDomainEvents();

        registerDelay(flight, DelayKind.ARRIVAL, 15);

        assertEquals(std.plus(Duration.ofMinutes(30)), flight.estimatedDeparture());
        assertEquals(sta.plus(Duration.ofMinutes(45)), flight.estimatedArrival());
        assertEquals(1, flight.getArrival().getDelays().size());

        List<IntegrationMessage> events = flight.getDomainEvents();
        assertEquals(1, events.size());
        assertEquals(4, assertInstanceOf(EstimatedArrivalChangedEvent.class, events.getFirst()).sequence());
    }

    @Test
    void delayOverTwelveHoursInTotalIsRefused() {
        Flight flight = newFlight();
        registerDelay(flight, DelayKind.DEPARTURE, 400);
        flight.clearDomainEvents();

        assertThrows(DelayLimitException.class, () -> registerDelay(flight, DelayKind.DEPARTURE, 400));
        assertEquals(std.plus(Duration.ofMinutes(400)), flight.estimatedDeparture());
        assertTrue(flight.getDomainEvents().isEmpty());
    }

    @Test
    void correctionOverTwelveHoursInTotalIsRefused() {
        Flight flight = newFlight();
        registerDelay(flight, DelayKind.DEPARTURE, 400);
        DelayId arrivalDelay = registerDelay(flight, DelayKind.ARRIVAL, 300);

        assertThrows(DelayLimitException.class, () -> flight.changeDelay(arrivalDelay, 330, "still waiting"));
    }

    @Test
    void correctingTheMinutesAnnouncesTheNewEstimates() {
        Flight flight = newFlight();
        DelayId delay = registerDelay(flight, DelayKind.DEPARTURE, 30);
        flight.clearDomainEvents();

        flight.changeDelay(delay, 50, "aircraft came in later");

        assertEquals(std.plus(Duration.ofMinutes(50)), flight.estimatedDeparture());
        assertEquals(2, flight.getDomainEvents().size());
    }

    @Test
    void correctingOnlyTheDescriptionAnnouncesNothing() {
        Flight flight = newFlight();
        DelayId delay = registerDelay(flight, DelayKind.DEPARTURE, 30);
        flight.clearDomainEvents();

        flight.changeDelay(delay, 30, "late inbound aircraft from MAD");

        assertTrue(flight.getDomainEvents().isEmpty());
    }

    @Test
    void removingTheLastDelayReturnsToTheSchedule() {
        Flight flight = newFlight();
        DelayId delay = registerDelay(flight, DelayKind.DEPARTURE, 30);
        flight.clearDomainEvents();

        flight.removeDelay(delay);

        assertEquals(std, flight.estimatedDeparture());
        assertEquals(sta, flight.estimatedArrival());
        assertEquals(2, flight.getDomainEvents().size());
    }

    @Test
    void departureWithoutTheFinalLoadIsRefused() {
        Flight flight = newFlight();

        assertThrows(FinalLoadNotReceivedException.class, () -> flight.recordActualDeparture(std, now, policy));
        assertEquals(FlightState.SCHEDULED, flight.state());
    }

    @Test
    void departureAndArrivalChangeTheStateAndAreAnnounced() {
        Flight flight = newFlight();
        flight.receiveFinalLoad();

        flight.recordActualDeparture(std, now, policy);
        assertEquals(FlightState.DEPARTED, flight.state());
        FlightDepartedEvent departed = assertInstanceOf(FlightDepartedEvent.class, flight.getDomainEvents().getLast());
        assertEquals(std, departed.atd());
        assertEquals(2, departed.sequence());

        flight.recordActualArrival(sta, now, policy);
        assertEquals(FlightState.LANDED, flight.state());
        FlightLandedEvent landed = assertInstanceOf(FlightLandedEvent.class, flight.getDomainEvents().getLast());
        assertEquals(sta, landed.ata());
        assertEquals(3, landed.sequence());
    }

    @Test
    void theToleranceComesFromThePolicy() {
        Flight flight = newFlight();
        flight.receiveFinalLoad();
        Instant atd = std.plus(Duration.ofMinutes(8));

        assertThrows(DelayRequiredException.class, () -> flight.recordActualDeparture(atd, now, policy));

        flight.recordActualDeparture(atd, now, new FlightPolicy(Duration.ofMinutes(10), Period.ofDays(7)));
        assertEquals(FlightState.DEPARTED, flight.state());
    }

    @Test
    void theSameFinalLoadTwiceChangesNothing() {
        Flight flight = newFlight();

        assertTrue(flight.receiveFinalLoad());
        assertFalse(flight.receiveFinalLoad());
    }

    @Test
    void removeAnnouncesTheRemovalWithTheNextSequence() {
        Flight flight = newFlight();
        registerDelay(flight, DelayKind.DEPARTURE, 30);

        flight.remove();

        FlightRemovedEvent removed = assertInstanceOf(FlightRemovedEvent.class, flight.getDomainEvents().getLast());
        assertEquals(4, removed.sequence());
    }
}
