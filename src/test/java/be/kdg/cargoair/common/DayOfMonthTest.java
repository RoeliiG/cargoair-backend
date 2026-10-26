package be.kdg.cargoair.common;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DayOfMonthTest {

    @Test
    void sameDayIsToday() {
        LocalDate date = DayOfMonth.resolve(9, LocalDate.of(2027, 1, 9));

        assertEquals(LocalDate.of(2027, 1, 9), date);
    }

    @Test
    void dayJustBeforeMidnightIsYesterday() {
        // read on 10 January at 00:02
        LocalDate date = DayOfMonth.resolve(9, LocalDate.of(2027, 1, 10));

        assertEquals(LocalDate.of(2027, 1, 9), date);
    }

    @Test
    void dayJustAfterMidnightIsTomorrow() {
        // read on 8 January at 23:58
        LocalDate date = DayOfMonth.resolve(9, LocalDate.of(2027, 1, 8));

        assertEquals(LocalDate.of(2027, 1, 9), date);
    }

    @Test
    void equallyNearTakesTheFutureDate() {
        // 1 April and 1 May are both 15 days away
        LocalDate date = DayOfMonth.resolve(1, LocalDate.of(2027, 4, 16));

        assertEquals(LocalDate.of(2027, 5, 1), date);
    }

    @Test
    void nextMonthAtTheEndOfTheMonth() {
        LocalDate date = DayOfMonth.resolve(2, LocalDate.of(2027, 1, 30));

        assertEquals(LocalDate.of(2027, 2, 2), date);
    }

    @Test
    void previousMonthAtTheStartOfTheMonth() {
        LocalDate date = DayOfMonth.resolve(30, LocalDate.of(2027, 2, 1));

        assertEquals(LocalDate.of(2027, 1, 30), date);
    }

    @Test
    void nextYearAtTheEndOfDecember() {
        LocalDate date = DayOfMonth.resolve(1, LocalDate.of(2026, 12, 31));

        assertEquals(LocalDate.of(2027, 1, 1), date);
    }

    @Test
    void previousYearAtTheStartOfJanuary() {
        LocalDate date = DayOfMonth.resolve(31, LocalDate.of(2027, 1, 1));

        assertEquals(LocalDate.of(2026, 12, 31), date);
    }

    @Test
    void thirtiethOfFebruaryIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> DayOfMonth.resolve(30, LocalDate.of(2027, 2, 15)));
    }

    @Test
    void dayZeroIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> DayOfMonth.resolve(0, LocalDate.of(2027, 1, 9)));
    }

    @Test
    void dayThirtyTwoIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> DayOfMonth.resolve(32, LocalDate.of(2027, 1, 9)));
    }

    @Test
    void missingReadDateIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> DayOfMonth.resolve(9, null));
    }
}
