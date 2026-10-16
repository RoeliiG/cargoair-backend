package be.kdg.cargoair.common.messages;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

// SSM from the schedule feed, times in utc
public record ScheduleMessage(UUID messageId, Instant producedAt, int formatVersion,
                              LocalDate periodFrom, LocalDate periodTo, List<DayOfWeek> weekdays,
                              LocalTime departureTime, LocalTime arrivalTime, String flightNumber,
                              String departureAirport, String arrivalAirport, String aircraftRegistration)
        implements IntegrationMessage {

    public static final int FORMAT_VERSION = 1;

    public ScheduleMessage {
        weekdays = List.copyOf(weekdays);
    }

    public ScheduleMessage(LocalDate periodFrom, LocalDate periodTo, List<DayOfWeek> weekdays,
                           LocalTime departureTime, LocalTime arrivalTime, String flightNumber,
                           String departureAirport, String arrivalAirport, String aircraftRegistration) {
        this(UUID.randomUUID(), Instant.now(), FORMAT_VERSION, periodFrom, periodTo, weekdays,
                departureTime, arrivalTime, flightNumber, departureAirport, arrivalAirport, aircraftRegistration);
    }
}
