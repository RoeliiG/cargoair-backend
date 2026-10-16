package be.kdg.cargoair.common;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlightKeyTest {

    private final LocalDate date = LocalDate.of(2027, 1, 9);
    private final Airport brussels = new Airport("BRU");

    @Test
    void validFlightKeyIsCreated() {
        FlightKey key = new FlightKey("HJ221", date, brussels);

        assertEquals("HJ221", key.flightNumber());
        assertEquals(date, key.scheduledDepartureDate());
        assertEquals(brussels, key.departureAirport());
    }

    @Test
    void designatorWithADigitIsAccepted() {
        assertDoesNotThrow(() -> new FlightKey("3V11", date, brussels));
    }

    @Test
    void suffixLetterIsAccepted() {
        assertDoesNotThrow(() -> new FlightKey("HJ221A", date, brussels));
    }

    @Test
    void flightNumberWithoutDigitsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightKey("HJ", date, brussels));
    }

    @Test
    void lowerCaseFlightNumberIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightKey("hj221", date, brussels));
    }

    @Test
    void moreThanFourDigitsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightKey("HJ22145", date, brussels));
    }

    @Test
    void missingFlightNumberIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightKey(null, date, brussels));
    }

    @Test
    void missingDateIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightKey("HJ221", null, brussels));
    }

    @Test
    void missingAirportIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new FlightKey("HJ221", date, null));
    }
}
