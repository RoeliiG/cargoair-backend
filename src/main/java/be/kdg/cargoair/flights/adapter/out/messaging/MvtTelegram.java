package be.kdg.cargoair.flights.adapter.out.messaging;

import be.kdg.cargoair.common.DayOfMonth;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// the IATA movement telegram for partners, e.g. MVT / HJ221/09.SXBAA.BRU / ED0645, all times in UTC
public record MvtTelegram(MovementType type,
                          String flightNumber,
                          LocalDate scheduledDepartureDate,
                          String registration,
                          String airport,
                          Instant time) {

    private static final Pattern FLIGHT_LINE = Pattern.compile("^([A-Z0-9]{2}\\d{1,4}[A-Z]?)/(\\d{2})\\.([A-Z0-9]+)\\.([A-Z]{3})$");
    private static final Pattern MOVEMENT_LINE = Pattern.compile("^(ED|EA|AD|AA)(\\d{2})(\\d{2})$");
    private static final DateTimeFormatter HOURS_MINUTES = DateTimeFormatter.ofPattern("HHmm").withZone(ZoneOffset.UTC);

    public MvtTelegram {
        if (type == null || flightNumber == null || scheduledDepartureDate == null || registration == null
                || airport == null || time == null) {
            throw new IllegalArgumentException("Every part of a telegram must be given");
        }
    }

    // the telegram only carries the day of the month and the time, no full dates
    public String toText() {
        return "MVT\n"
                + flightNumber + "/" + String.format("%02d", scheduledDepartureDate.getDayOfMonth())
                + "." + registration + "." + airport + "\n"
                + type + HOURS_MINUTES.format(time);
    }

    // the full dates are derived from the moment the telegram is read
    public static MvtTelegram read(String text, Instant readAt) {
        String[] lines = text.strip().split("\\R");
        if (lines.length != 3 || !lines[0].equals("MVT")) {
            throw new IllegalArgumentException("A telegram has three lines and starts with MVT: " + text);
        }
        Matcher flight = FLIGHT_LINE.matcher(lines[1]);
        Matcher movement = MOVEMENT_LINE.matcher(lines[2]);
        if (!flight.matches() || !movement.matches()) {
            throw new IllegalArgumentException("Invalid telegram: " + text);
        }
        int hours = Integer.parseInt(movement.group(2));
        int minutes = Integer.parseInt(movement.group(3));
        if (hours > 23 || minutes > 59) {
            throw new IllegalArgumentException("Invalid time in telegram: " + lines[2]);
        }

        LocalDate date = DayOfMonth.resolve(Integer.parseInt(flight.group(2)), LocalDate.ofInstant(readAt, ZoneOffset.UTC));
        Instant time = nearestMoment(LocalTime.of(hours, minutes), readAt);
        return new MvtTelegram(MovementType.valueOf(movement.group(1)), flight.group(1), date, flight.group(3),
                flight.group(4), time);
    }

    // within twelve hours before or after reading, so it can fall on the day before or after
    private static Instant nearestMoment(LocalTime time, Instant readAt) {
        LocalDate readDate = LocalDate.ofInstant(readAt, ZoneOffset.UTC);
        Instant nearest = null;
        for (int i = -1; i <= 1; i++) {
            Instant candidate = readDate.plusDays(i).atTime(time).toInstant(ZoneOffset.UTC);
            // <= so the future moment wins on a tie
            if (nearest == null || distance(candidate, readAt).compareTo(distance(nearest, readAt)) <= 0) {
                nearest = candidate;
            }
        }
        return nearest;
    }

    private static Duration distance(Instant moment, Instant readAt) {
        return Duration.between(readAt, moment).abs();
    }
}
