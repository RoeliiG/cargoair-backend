package be.kdg.cargoair.loading.domain.deck;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Boeing747FreighterMainDeckTest {

    private final FloorPlan deck = new Boeing747FreighterMainDeck();

    @Test
    void hasThirtyFourPositionsFromNoseToTail() {
        List<Position> positions = deck.positions();

        assertEquals(34, positions.size());
        assertEquals(new Position("A1"), positions.get(0));
        assertEquals(new Position("CL"), positions.get(3));
        assertEquals(new Position("X"), positions.get(33));
    }

    @Test
    void doorIsAtRowRLeft() {
        assertEquals(new Position("RL"), deck.door());
    }

    @Test
    void noseAndTailAreInTheMiddle() {
        assertEquals(Side.MIDDLE, deck.sideOf(new Position("B1")));
        assertEquals(Side.MIDDLE, deck.sideOf(new Position("X")));
        assertEquals(Side.LEFT, deck.sideOf(new Position("LL")));
        assertEquals(Side.RIGHT, deck.sideOf(new Position("LR")));
    }

    @Test
    void unknownPositionIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> deck.sideOf(new Position("ZL")));
    }

    @Test
    void leftPositionGoesAlongTheLeftSide() {
        assertEquals(List.of(List.of("PL", "RL")), routes("ML"));
    }

    @Test
    void rightPositionGoesAlongTheRightSideAndCrossesToTheDoor() {
        assertEquals(List.of(List.of("PR", "RR", "RL")), routes("MR"));
        assertEquals(List.of(List.of("RL")), routes("RR"));
    }

    @Test
    void rowsBehindTheDoorMoveForward() {
        assertEquals(List.of(List.of("TR", "SR", "RR", "RL")), routes("UR"));
    }

    @Test
    void doorPositionNeedsNothingClear() {
        assertEquals(List.of(List.of()), routes("RL"));
    }

    @Test
    void nosePositionNeedsRowCThenOneSide() {
        assertEquals(List.of(
                List.of("CL", "CR", "DL", "EL", "FL", "GL", "HL", "JL", "KL", "LL", "ML", "PL", "RL"),
                List.of("CL", "CR", "DR", "ER", "FR", "GR", "HR", "JR", "KR", "LR", "MR", "PR", "RR", "RL")
        ), routes("B1"));
    }

    @Test
    void tailPositionNeedsRowUThenOneSide() {
        assertEquals(List.of(
                List.of("UL", "UR", "TL", "SL", "RL"),
                List.of("UL", "UR", "TR", "SR", "RR", "RL")
        ), routes("X"));
    }

    // position codes are easier to read in the asserts
    private List<List<String>> routes(String code) {
        List<List<String>> routes = new ArrayList<>();
        for (List<Position> route : deck.routesToDoor(new Position(code))) {
            List<String> codes = new ArrayList<>();
            for (Position position : route) {
                codes.add(position.code());
            }
            routes.add(codes);
        }
        return routes;
    }
}
