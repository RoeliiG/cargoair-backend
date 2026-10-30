package be.kdg.cargoair.flights.adapter.out.messaging;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MvtTelegramTest {

    private MvtTelegram read(String type, String readAt) {
        return MvtTelegram.read("MVT\nHJ221/09.SXBAA.BRU\n" + type, Instant.parse(readAt));
    }

    @Test
    void telegramIsWrittenAsThreeLines() {
        MvtTelegram telegram = new MvtTelegram(MovementType.ED, "HJ221", LocalDate.of(2027, 1, 9), "SXBAA", "BRU",
                Instant.parse("2027-01-09T06:45:00Z"));

        assertEquals("MVT\nHJ221/09.SXBAA.BRU\nED0645", telegram.toText());
    }

    @Test
    void writtenTelegramCanBeReadBack() {
        MvtTelegram telegram = new MvtTelegram(MovementType.AA, "HJ221", LocalDate.of(2027, 1, 9), "SXBAA", "JFK",
                Instant.parse("2027-01-10T07:30:00Z"));

        assertEquals(telegram, MvtTelegram.read(telegram.toText(), Instant.parse("2027-01-10T08:00:00Z")));
    }

    @Test
    void estimatedDepartureAtNoon() {
        MvtTelegram telegram = read("ED1200", "2027-01-09T09:00:00Z");

        assertEquals(LocalDate.of(2027, 1, 9), telegram.scheduledDepartureDate());
        assertEquals(Instant.parse("2027-01-09T12:00:00Z"), telegram.time());
    }

    @Test
    void departedYesterday() {
        MvtTelegram telegram = read("AD2355", "2027-01-10T00:02:00Z");

        assertEquals(LocalDate.of(2027, 1, 9), telegram.scheduledDepartureDate());
        assertEquals(Instant.parse("2027-01-09T23:55:00Z"), telegram.time());
    }

    @Test
    void expectedTomorrow() {
        MvtTelegram telegram = read("ED0015", "2027-01-08T23:58:00Z");

        assertEquals(LocalDate.of(2027, 1, 9), telegram.scheduledDepartureDate());
        assertEquals(Instant.parse("2027-01-09T00:15:00Z"), telegram.time());
    }

    @Test
    void delayedPastMidnight() {
        MvtTelegram telegram = read("ED0015", "2027-01-09T23:58:00Z");

        assertEquals(LocalDate.of(2027, 1, 9), telegram.scheduledDepartureDate());
        assertEquals(Instant.parse("2027-01-10T00:15:00Z"), telegram.time());
    }

    @Test
    void exactlyTwelveHoursAwayTakesTheFutureMoment() {
        MvtTelegram telegram = read("ED1200", "2027-01-09T00:00:00Z");

        assertEquals(Instant.parse("2027-01-09T12:00:00Z"), telegram.time());
    }

    @Test
    void invalidTelegramIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> read("XX0645", "2027-01-09T09:00:00Z"));
        assertThrows(IllegalArgumentException.class, () -> read("ED2460", "2027-01-09T09:00:00Z"));
        assertThrows(IllegalArgumentException.class,
                () -> MvtTelegram.read("MVT\nHJ221-09.SXBAA.BRU\nED0645", Instant.parse("2027-01-09T09:00:00Z")));
    }
}
