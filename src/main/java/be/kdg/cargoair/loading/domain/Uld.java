package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.deck.Position;

// a booked uld, position is null while it is not on the deck
public record Uld(UldCode code, Weight weight, Airport destination, Position position) {

    public boolean isPlaced() {
        return position != null;
    }
}
