package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.loading.domain.checks.CheckKind;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoadPolicyTest {

    private LoadPolicy policy(long openingMinutes, long closingMinutes, String percent) {
        return new LoadPolicy(Duration.ofMinutes(openingMinutes), Duration.ofMinutes(closingMinutes),
                new BigDecimal(percent), CheckKind.HARD);
    }

    @Test
    void defaultSettingsAreValid() {
        assertDoesNotThrow(() -> policy(720, 20, "10"));
    }

    @Test
    void closingAtEtdIsAllowed() {
        assertDoesNotThrow(() -> policy(720, 0, "10"));
    }

    @Test
    void zeroPercentIsAllowed() {
        assertDoesNotThrow(() -> policy(720, 20, "0"));
    }

    @Test
    void negativeOpeningIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(-1, 20, "10"));
    }

    @Test
    void negativeClosingIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(720, -1, "10"));
    }

    @Test
    void openingEqualToClosingIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(20, 20, "10"));
    }

    @Test
    void openingAfterClosingIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(10, 20, "10"));
    }

    @Test
    void negativePercentIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(720, 20, "-1"));
    }

    @Test
    void highestPercentTheDatabaseCanStoreIsAllowed() {
        assertDoesNotThrow(() -> policy(720, 20, "999.99"));
    }

    @Test
    void percentAboveWhatTheDatabaseCanStoreIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(720, 20, "1000"));
    }

    @Test
    void percentWithThreeDecimalsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> policy(720, 20, "10.123"));
    }
}
