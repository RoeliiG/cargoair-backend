package be.kdg.cargoair.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AirportTest {

    @Test
    void threeCapitalLettersIsAValidAirport() {
        Airport airport = new Airport("BRU");

        assertEquals("BRU", airport.code());
    }

    @Test
    void lowerCaseCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Airport("bru"));
    }

    @Test
    void tooShortCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Airport("BR"));
    }

    @Test
    void tooLongCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Airport("BRUX"));
    }

    @Test
    void missingCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Airport(null));
    }
}
