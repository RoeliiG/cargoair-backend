package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;

import java.util.ArrayList;
import java.util.List;

public class NotAllCargoLoadedCheck implements LoadCheck {

    public static final String NAME = "Not all cargo loaded";

    @Override
    public CheckResult run(List<Uld> ulds, FloorPlan floorPlan, Airport destination, LoadPolicy policy) {
        List<String> leftBehind = new ArrayList<>();
        for (Uld uld : ulds) {
            if (!uld.isPlaced()) {
                leftBehind.add(uld.code().code());
            }
        }
        if (leftBehind.isEmpty()) {
            return CheckResult.pass(NAME, CheckKind.SOFT);
        }
        return CheckResult.fail(NAME, CheckKind.SOFT, "Without a position: " + String.join(", ", leftBehind));
    }
}
