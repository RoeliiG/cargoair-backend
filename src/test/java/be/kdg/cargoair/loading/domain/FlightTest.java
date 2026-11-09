package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.common.messages.LoadDeclaredFinalEvent;
import be.kdg.cargoair.loading.domain.checks.CheckKind;
import be.kdg.cargoair.loading.domain.checks.NotAllCargoLoadedCheck;
import be.kdg.cargoair.loading.domain.deck.Position;
import be.kdg.cargoair.loading.domain.exceptions.FinalLoadRefusedException;
import be.kdg.cargoair.loading.domain.exceptions.LoadStateException;
import be.kdg.cargoair.loading.domain.exceptions.PositionNotAvailableException;
import be.kdg.cargoair.loading.domain.exceptions.UldNotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightTest {

    private final Instant std = Instant.parse("2027-01-09T08:00:00Z");
    private final Airport jfk = new Airport("JFK");
    private final Instant insideWindow = Instant.parse("2027-01-09T06:00:00Z");
    private final LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
            BigDecimal.TEN, CheckKind.HARD);

    @Test
    void announcedFlightHasEtdEqualToStd() {
        Flight flight = flight();

        assertEquals(std, flight.getEstimatedDeparture());
        assertFalse(flight.isDeparted());
    }

    @Test
    void newerEstimateMovesEtd() {
        Flight flight = flight();

        assertTrue(flight.estimateDeparture(std.plusSeconds(1800), 2));

        assertEquals(std.plusSeconds(1800), flight.getEstimatedDeparture());
    }

    @Test
    void olderEstimateIsIgnored() {
        Flight flight = flight();
        flight.estimateDeparture(std.plusSeconds(3600), 3);

        assertFalse(flight.estimateDeparture(std.plusSeconds(1800), 2));

        assertEquals(std.plusSeconds(3600), flight.getEstimatedDeparture());
    }

    @Test
    void sameUldCodeIsBookedOnce() {
        Flight flight = flight();

        assertTrue(flight.book(code("AKE10001R7"), weight(), jfk));
        assertFalse(flight.book(code("AKE10001R7"), weight(), jfk));

        assertEquals(1, flight.getUlds().size());
    }

    @Test
    void bookingAfterDepartureIsRefused() {
        Flight flight = flight();
        flight.markDeparted(2);

        assertThrows(LoadStateException.class, () -> flight.book(code("AKE10001R7"), weight(), jfk));
    }

    @Test
    void uldGetsAPositionInsideTheWindow() {
        Flight flight = bookedFlight();

        flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy);

        assertEquals(new Position("CL"), flight.getUlds().get(0).position());
    }

    @Test
    void uldCanMoveToAnotherPosition() {
        Flight flight = bookedFlight();
        flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy);

        flight.givePosition(code("AKE10001R7"), new Position("CR"), insideWindow, policy);

        assertEquals(new Position("CR"), flight.getUlds().get(0).position());
    }

    @Test
    void uldCanBeTakenOffTheDeck() {
        Flight flight = bookedFlight();
        flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy);

        flight.takeOffDeck(code("AKE10001R7"), insideWindow, policy);

        assertFalse(flight.getUlds().get(0).isPlaced());
    }

    @Test
    void occupiedPositionIsRefused() {
        Flight flight = bookedFlight();
        flight.book(code("AKE10002R7"), weight(), jfk);
        flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy);

        assertThrows(PositionNotAvailableException.class,
                () -> flight.givePosition(code("AKE10002R7"), new Position("CL"), insideWindow, policy));
    }

    @Test
    void positionNotOnTheFloorPlanIsRefused() {
        Flight flight = bookedFlight();

        assertThrows(PositionNotAvailableException.class,
                () -> flight.givePosition(code("AKE10001R7"), new Position("ZL"), insideWindow, policy));
    }

    @Test
    void uldThatIsNotBookedIsNotFound() {
        Flight flight = bookedFlight();

        assertThrows(UldNotFoundException.class,
                () -> flight.givePosition(code("AKE19999R7"), new Position("CL"), insideWindow, policy));
    }

    @Test
    void positionOutsideTheWindowIsRefused() {
        Flight flight = bookedFlight();

        // the window closes 20 minutes before ETD
        assertThrows(LoadStateException.class,
                () -> flight.givePosition(code("AKE10001R7"), new Position("CL"), std.minusSeconds(1200), policy));
    }

    @Test
    void positionAfterDepartureIsRefused() {
        Flight flight = bookedFlight();
        flight.markDeparted(2);

        assertThrows(LoadStateException.class,
                () -> flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy));
    }

    @Test
    void reportIsAvailableOutsideTheWindow() {
        Flight flight = bookedFlight();

        assertEquals(3, flight.report(policy).results().size());
    }

    @Test
    void checkOutsideTheWindowIsRefused() {
        Flight flight = bookedFlight();

        assertThrows(LoadStateException.class, () -> flight.check(std, policy));
    }

    @Test
    void checkAfterAnEarlyDepartureIsRefused() {
        Flight flight = bookedFlight();
        flight.markDeparted(2);

        assertThrows(LoadStateException.class, () -> flight.check(insideWindow, policy));
    }

    @Test
    void finalLoadWithConfirmedWarningSendsCpmWithPlacedUldsOnly() {
        Flight flight = balancedFlightWithOneUldLeft();

        flight.declareFinal(List.of(NotAllCargoLoadedCheck.NAME), insideWindow, policy);

        assertTrue(flight.isLoadFinal());
        LoadDeclaredFinalEvent cpm = (LoadDeclaredFinalEvent) flight.getDomainEvents().get(0);
        assertEquals(2, cpm.ulds().size());
    }

    @Test
    void unconfirmedWarningBlocksTheFinalLoad() {
        Flight flight = balancedFlightWithOneUldLeft();

        assertThrows(FinalLoadRefusedException.class, () -> flight.declareFinal(List.of(), insideWindow, policy));
        assertFalse(flight.isLoadFinal());
    }

    @Test
    void failingHardCheckBlocksTheFinalLoad() {
        Flight flight = bookedFlight();
        flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy);

        assertThrows(FinalLoadRefusedException.class, () -> flight.declareFinal(List.of(), insideWindow, policy));
    }

    @Test
    void finalLoadDoesNotChangeAnymoreButStillTakesBookings() {
        Flight flight = balancedFlightWithOneUldLeft();
        flight.declareFinal(List.of(NotAllCargoLoadedCheck.NAME), insideWindow, policy);

        assertThrows(LoadStateException.class,
                () -> flight.givePosition(code("AKE10003R7"), new Position("DL"), insideWindow, policy));
        assertTrue(flight.book(code("AKE10004R7"), weight(), jfk));
    }

    // CL and CR weigh the same, AKE10003R7 has no position so there is one soft warning
    private Flight balancedFlightWithOneUldLeft() {
        Flight flight = bookedFlight();
        flight.book(code("AKE10002R7"), weight(), jfk);
        flight.book(code("AKE10003R7"), weight(), jfk);
        flight.givePosition(code("AKE10001R7"), new Position("CL"), insideWindow, policy);
        flight.givePosition(code("AKE10002R7"), new Position("CR"), insideWindow, policy);
        return flight;
    }

    private Flight bookedFlight() {
        Flight flight = flight();
        flight.book(code("AKE10001R7"), weight(), jfk);
        return flight;
    }

    private Flight flight() {
        FlightKey key = new FlightKey("KD101", LocalDate.of(2027, 1, 9), new Airport("BRU"));
        return Flight.announce(FlightId.of(UUID.randomUUID()), 1, key, jfk, std);
    }

    private UldCode code(String code) {
        return new UldCode(code);
    }

    private Weight weight() {
        return new Weight(new BigDecimal("1000"), WeightUnit.KG);
    }
}
