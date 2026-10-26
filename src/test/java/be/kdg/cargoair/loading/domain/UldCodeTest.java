package be.kdg.cargoair.loading.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UldCodeTest {

    @Test
    void codeFromTheAssignmentIsValid() {
        UldCode code = new UldCode("AKE16689R7");

        assertEquals("AKE16689R7", code.code());
    }

    @Test
    void fourDigitSerialIsAccepted() {
        assertDoesNotThrow(() -> new UldCode("PMC1234AB"));
    }

    @Test
    void lowerCaseCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new UldCode("ake16689r7"));
    }

    @Test
    void tooShortSerialIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new UldCode("AKE123R7"));
    }

    @Test
    void missingOwnerCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new UldCode("AKE16689"));
    }

    @Test
    void missingCodeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new UldCode(null));
    }
}
