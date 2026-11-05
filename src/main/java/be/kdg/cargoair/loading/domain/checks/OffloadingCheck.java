package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;
import be.kdg.cargoair.loading.domain.deck.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OffloadingCheck implements LoadCheck {

    public static final String NAME = "Offloading";

    @Override
    public CheckResult run(List<Uld> ulds, FloorPlan floorPlan, Airport destination, LoadPolicy policy) {
        Map<Uld, List<Uld>> blocked = blocked(ulds, floorPlan, destination);
        if (blocked.isEmpty()) {
            return CheckResult.pass(NAME, policy.offloadingKind());
        }

        List<String> problems = new ArrayList<>();
        for (Map.Entry<Uld, List<Uld>> entry : blocked.entrySet()) {
            problems.add(describe(entry.getKey()) + " is blocked by " + describeAll(entry.getValue()));
        }
        return CheckResult.fail(NAME, policy.offloadingKind(), String.join("; ", problems));
    }

    // each uld for our destination that cannot get out, with the ulds in its way
    public Map<Uld, List<Uld>> blocked(List<Uld> ulds, FloorPlan floorPlan, Airport destination) {
        Map<Position, Uld> onDeck = new HashMap<>();
        for (Uld uld : ulds) {
            if (uld.isPlaced()) {
                onDeck.put(uld.position(), uld);
            }
        }

        Map<Uld, List<Uld>> blocked = new LinkedHashMap<>();
        for (Uld uld : ulds) {
            if (!uld.isPlaced() || !uld.destination().equals(destination)) {
                continue;
            }
            List<Uld> blockers = blockersOf(uld, floorPlan, onDeck, destination);
            if (!blockers.isEmpty()) {
                blocked.put(uld, blockers);
            }
        }
        return blocked;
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
