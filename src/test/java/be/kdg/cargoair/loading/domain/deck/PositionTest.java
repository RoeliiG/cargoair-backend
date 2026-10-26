package be.kdg.cargoair.loading.domain.deck;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PositionTest {

    @Test
    void nosePositionIsAccepted() {
        assertDoesNotThrow(() -> new Position("A1"));
    }

    @Test
    void sidePositionIsAccepted() {
        assertDoesNotThrow(() -> new Position("CL"));
    }

    @Test
    void tailPositionIsAccepted() {
        assertDoesNotThrow(() -> new Position("X"));
    }

    @Test
    void lowerCasePositionIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Position("cl"));
    }

    @Test
    void tooLongPositionIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Position("CLR"));
    }

    @Test
    void missingPositionIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Position(null));
    }
}
