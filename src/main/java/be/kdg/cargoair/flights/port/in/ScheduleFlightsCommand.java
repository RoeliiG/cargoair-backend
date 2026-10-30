package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.flights.domain.FlightSchedule;

import java.util.UUID;

// the message id is only kept for the log lines
public record ScheduleFlightsCommand(UUID messageId, FlightSchedule schedule) {

    public ScheduleFlightsCommand {
        if (messageId == null || schedule == null) {
            throw new IllegalArgumentException("Message id and schedule must not be null");
        }
    }
}
