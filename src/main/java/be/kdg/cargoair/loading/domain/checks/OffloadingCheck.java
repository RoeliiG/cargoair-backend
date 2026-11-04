package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;
import be.kdg.cargoair.loading.domain.deck.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OffloadingCheck implements LoadCheck {

    public static final String NAME = "Offloading";

    @Override
    public CheckResult run(List<Uld> ulds, FloorPlan floorPlan, Airport destination, LoadPolicy policy) {
        Map<Position, Uld> onDeck = new HashMap<>();
        for (Uld uld : ulds) {
            if (uld.isPlaced()) {
                onDeck.put(uld.position(), uld);
            }
        }

        List<String> problems = new ArrayList<>();
        for (Uld uld : ulds) {
            if (!uld.isPlaced() || !uld.destination().equals(destination)) {
                continue;
            }
            List<Uld> blockers = blockersOf(uld, floorPlan, onDeck, destination);
            if (!blockers.isEmpty()) {
                problems.add(describe(uld) + " is blocked by " + describeAll(blockers));
            }
        }

        if (problems.isEmpty()) {
            return CheckResult.pass(NAME, policy.offloadingKind());
        }
        return CheckResult.fail(NAME, policy.offloadingKind(), String.join("; ", problems));
    }

    // empty when one route is clear, ulds for our destination can go out first so they never block
    private List<Uld> blockersOf(Uld uld, FloorPlan floorPlan, Map<Position, Uld> onDeck, Airport destination) {
        List<Uld> blockers = new ArrayList<>();
        for (List<Position> route : floorPlan.routesToDoor(uld.position())) {
            List<Uld> onRoute = new ArrayList<>();
            for (Position position : route) {
                Uld other = onDeck.get(position);
                if (other != null && !other.destination().equals(destination)) {
                    onRoute.add(other);
                }
            }
            if (onRoute.isEmpty()) {
                return List.of();
            }
            for (Uld blocker : onRoute) {
                if (!blockers.contains(blocker)) {
                    blockers.add(blocker);
                }
            }
        }
        return blockers;
    }

    private String describe(Uld uld) {
        return uld.code().code() + " on " + uld.position().code();
    }

    private String describeAll(List<Uld> ulds) {
        List<String> descriptions = new ArrayList<>();
        for (Uld uld : ulds) {
            descriptions.add(describe(uld));
        }
        return String.join(", ", descriptions);
    }
}
