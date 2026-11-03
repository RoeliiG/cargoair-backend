package be.kdg.cargoair.loading.domain.deck;

import java.util.ArrayList;
import java.util.List;

public class Boeing747FreighterMainDeck implements FloorPlan {

    private static final List<String> NOSE = List.of("A1", "A2", "B1");
    private static final String ROWS = "CDEFGHJKLMPRSTU";
    private static final String TAIL = "X";
    private static final char DOOR_ROW = 'R';
    private static final Position DOOR = new Position("RL");

    @Override
    public List<Position> positions() {
        List<Position> positions = new ArrayList<>();
        for (String code : NOSE) {
            positions.add(new Position(code));
        }
        for (char row : ROWS.toCharArray()) {
            positions.add(position(row, "L"));
            positions.add(position(row, "R"));
        }
        positions.add(new Position(TAIL));
        return positions;
    }

    @Override
    public Side sideOf(Position position) {
        requireOnDeck(position);
        String code = position.code();
        if (NOSE.contains(code) || code.equals(TAIL)) {
            return Side.MIDDLE;
        }
        return code.endsWith("L") ? Side.LEFT : Side.RIGHT;
    }

    @Override
    public Position door() {
        return DOOR;
    }

    @Override
    public List<List<Position>> routesToDoor(Position position) {
        Side side = sideOf(position);
        String code = position.code();
        if (NOSE.contains(code)) {
            return throughRow('C');
        }
        if (code.equals(TAIL)) {
            return throughRow('U');
        }
        char row = code.charAt(0);
        if (side == Side.LEFT) {
            return List.of(alongSide(row, "L"));
        }
        return List.of(alongSide(row, "R"));
    }

    // both positions of the row must be clear, then the uld goes along the left or the right side
    private List<List<Position>> throughRow(char row) {
        List<Position> viaLeft = new ArrayList<>(List.of(position(row, "L"), position(row, "R")));
        viaLeft.addAll(alongSide(row, "L"));
        List<Position> viaRight = new ArrayList<>(List.of(position(row, "L"), position(row, "R")));
        viaRight.addAll(alongSide(row, "R"));
        return List.of(viaLeft, viaRight);
    }

    // the positions passed from this row to the door, without the start position
    private List<Position> alongSide(char row, String side) {
        List<Position> route = new ArrayList<>();
        int index = ROWS.indexOf(row);
        int doorIndex = ROWS.indexOf(DOOR_ROW);
        int step = index < doorIndex ? 1 : -1;
        while (index != doorIndex) {
            index += step;
            route.add(position(ROWS.charAt(index), side));
        }
        // on the right side the uld crosses from RR to RL
        if (side.equals("R")) {
            route.add(DOOR);
        }
        return route;
    }

    private Position position(char row, String side) {
        return new Position(row + side);
    }

    private void requireOnDeck(Position position) {
        if (!positions().contains(position)) {
            throw new IllegalArgumentException("Position not on the 747 main deck: " + position.code());
        }
    }
}
