package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.deck.Position;

public record GivePositionCommand(FlightId flightId, UldCode code, Position position) {

    public GivePositionCommand {
        if (flightId == null || code == null || position == null) {
            throw new IllegalArgumentException("Flight id, ULD code and position must not be null");
        }
    }
}
