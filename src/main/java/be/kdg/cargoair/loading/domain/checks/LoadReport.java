package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;

import java.util.ArrayList;
import java.util.List;

public record LoadReport(List<CheckResult> results) {

    // a new check is added here
    private static final List<LoadCheck> CHECKS = List.of(
            new LateralBalanceCheck(),
            new OffloadingCheck(),
            new NotAllCargoLoadedCheck());

    public LoadReport {
        results = List.copyOf(results);
    }

    public static LoadReport of(List<Uld> ulds, FloorPlan floorPlan, Airport destination, LoadPolicy policy) {
        List<CheckResult> results = new ArrayList<>();
        for (LoadCheck check : CHECKS) {
            results.add(check.run(ulds, floorPlan, destination, policy));
        }
        return new LoadReport(results);
    }

    public boolean hardChecksPass() {
        for (CheckResult result : results) {
            if (result.kind() == CheckKind.HARD && !result.passed()) {
                return false;
            }
        }
        return true;
    }

    // names of the failed soft checks, the planner confirms these before the load is final
    public List<String> warnings() {
        List<String> warnings = new ArrayList<>();
        for (CheckResult result : results) {
            if (result.kind() == CheckKind.SOFT && !result.passed()) {
                warnings.add(result.name());
            }
        }
        return warnings;
    }
}
