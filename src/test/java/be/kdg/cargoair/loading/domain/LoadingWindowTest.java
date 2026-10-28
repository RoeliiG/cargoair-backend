package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.loading.domain.checks.CheckKind;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadingWindowTest {

    private final Instant std = Instant.parse("2027-01-09T08:00:00Z");
    private final LoadPolicy policy = new LoadPolicy(Duration.ofHours(12), Duration.ofMinutes(20),
            BigDecimal.TEN, CheckKind.HARD);

    @Test
    void opensTwelveHoursBeforeStdAndClosesTwentyMinutesBeforeEtd() {
        LoadingWindow window = LoadingWindow.of(std, std, policy);

        assertEquals(Instant.parse("2027-01-08T20:00:00Z"), window.opens());
        assertEquals(Instant.parse("2027-01-09T07:40:00Z"), window.closes());
    }

    @Test
    void openingMomentIsInside() {
        LoadingWindow window = LoadingWindow.of(std, std, policy);

        assertTrue(window.isOpenAt(Instant.parse("2027-01-08T20:00:00Z")));
        assertFalse(window.isOpenAt(Instant.parse("2027-01-08T19:59:59Z")));
    }

    @Test
    void closingMomentIsOutside() {
        LoadingWindow window = LoadingWindow.of(std, std, policy);

        assertTrue(window.isOpenAt(Instant.parse("2027-01-09T07:39:59Z")));
        assertFalse(window.isOpenAt(Instant.parse("2027-01-09T07:40:00Z")));
    }

    @Test
    void departureDelayMovesOnlyTheClosing() {
        Instant etd = std.plus(Duration.ofMinutes(45));

        LoadingWindow window = LoadingWindow.of(std, etd, policy);

        assertEquals(Instant.parse("2027-01-08T20:00:00Z"), window.opens());
        assertEquals(Instant.parse("2027-01-09T08:25:00Z"), window.closes());
        assertTrue(window.isOpenAt(Instant.parse("2027-01-09T08:00:00Z")));
    }
}
