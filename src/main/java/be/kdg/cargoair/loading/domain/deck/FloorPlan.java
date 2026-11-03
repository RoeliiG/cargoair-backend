package be.kdg.cargoair.loading.domain.deck;

import java.util.List;

// one aircraft type, another type gets its own implementation
public interface FloorPlan {

    // nose to tail
    List<Position> positions();

    Side sideOf(Position position);

    Position door();

    // every way to the door, a route holds the positions that must be clear
    List<List<Position>> routesToDoor(Position position);
}
