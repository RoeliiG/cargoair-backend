package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;

import java.util.List;

// a new check only needs a new implementation
public interface LoadCheck {

    CheckResult run(List<Uld> ulds, FloorPlan floorPlan, Airport destination, LoadPolicy policy);
}
