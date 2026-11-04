package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.FlightId;

import java.util.List;

// the names of the soft warnings the planner confirmed
public record DeclareFinalLoadCommand(FlightId flightId, List<String> confirmedWarnings) {

    public DeclareFinalLoadCommand {
        if (flightId == null) {
            throw new IllegalArgumentException("Flight id must not be null");
        }
        confirmedWarnings = confirmedWarnings == null ? List.of() : List.copyOf(confirmedWarnings);
    }
}
