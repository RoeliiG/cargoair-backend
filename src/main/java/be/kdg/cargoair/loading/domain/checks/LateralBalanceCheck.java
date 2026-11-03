package be.kdg.cargoair.loading.domain.checks;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.deck.FloorPlan;
import be.kdg.cargoair.loading.domain.deck.Side;

import java.math.BigDecimal;
import java.util.List;

public class LateralBalanceCheck implements LoadCheck {

    public static final String NAME = "Lateral balance";
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public CheckResult run(List<Uld> ulds, FloorPlan floorPlan, Airport destination, LoadPolicy policy) {
        BigDecimal left = BigDecimal.ZERO;
        BigDecimal right = BigDecimal.ZERO;
        for (Uld uld : ulds) {
            if (!uld.isPlaced()) {
                continue;
            }
            Side side = floorPlan.sideOf(uld.position());
            if (side == Side.LEFT) {
                left = left.add(uld.weight().inKilograms());
            } else if (side == Side.RIGHT) {
                right = right.add(uld.weight().inKilograms());
            }
        }

        BigDecimal lighter = left.min(right);
        BigDecimal heavier = left.max(right);
        // heavier * 100 <= lighter * (100 + limit), multiplying instead of dividing so nothing gets rounded
        BigDecimal maximumTimesHundred = lighter.multiply(HUNDRED.add(policy.maxLateralDifferencePercent()));
        if (heavier.multiply(HUNDRED).compareTo(maximumTimesHundred) <= 0) {
            return CheckResult.pass(NAME, CheckKind.HARD);
        }
        BigDecimal maximum = maximumTimesHundred.divide(HUNDRED);
        return CheckResult.fail(NAME, CheckKind.HARD, "Left " + kilograms(left) + ", right " + kilograms(right)
                + ", the heavier side may weigh at most " + kilograms(maximum));
    }

    private String kilograms(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString() + " kg";
    }
}
