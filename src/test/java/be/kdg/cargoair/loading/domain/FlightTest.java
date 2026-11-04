package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.exceptions.LoadStateException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightTest {

    private final Instant std = Instant.parse("2027-01-09T08:00:00Z");
    private final Airport jfk = new Airport("JFK");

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
