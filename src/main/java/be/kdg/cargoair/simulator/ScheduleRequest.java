package be.kdg.cargoair.simulator;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// times in utc, like the real schedule feed
public record ScheduleRequest(LocalDate periodFrom, LocalDate periodTo, List<DayOfWeek> weekdays,
                              LocalTime departureTime, LocalTime arrivalTime, String flightNumber,
                              String departureAirport, String arrivalAirport, String aircraftRegistration) {
}
