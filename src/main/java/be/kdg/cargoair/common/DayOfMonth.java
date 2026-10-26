package be.kdg.cargoair.common;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

// IATA messages only carry the day of the month, the full date is the nearest one to the moment of reading
public final class DayOfMonth {

    private DayOfMonth() {
    }

    public static LocalDate resolve(int day, LocalDate readOn) {
        if (day < 1 || day > 31) {
            throw new IllegalArgumentException("Invalid day of month: " + day);
        }
        if (readOn == null) {
            throw new IllegalArgumentException("Read date must not be null");
        }

        YearMonth nearestMonth = null;
        LocalDate nearestDate = null;
        YearMonth readMonth = YearMonth.from(readOn);
        for (int i = -1; i <= 1; i++) {
            YearMonth month = readMonth.plusMonths(i);
            // placed leniently, so 30 February becomes 2 March and can still be the nearest
            LocalDate candidate = month.atDay(1).plusDays(day - 1);
            // <= so the later month wins on a tie
            if (nearestDate == null || daysBetween(candidate, readOn) <= daysBetween(nearestDate, readOn)) {
                nearestMonth = month;
                nearestDate = candidate;
            }
        }

        if (!nearestMonth.isValidDay(day)) {
            throw new IllegalArgumentException("Day " + day + " does not exist in " + nearestMonth);
        }
        return nearestDate;
    }

    private static long daysBetween(LocalDate date, LocalDate readOn) {
        return Math.abs(ChronoUnit.DAYS.between(readOn, date));
    }
}
