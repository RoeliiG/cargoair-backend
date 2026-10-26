package be.kdg.cargoair.loading.domain;

import java.math.BigDecimal;

public record Weight(BigDecimal value, WeightUnit unit) {

    private static final BigDecimal KG_PER_LB = new BigDecimal("0.45359237");

    public Weight {
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException("Weight must be more than 0, got " + value);
        }
        if (unit == null) {
            throw new IllegalArgumentException("Weight unit must not be null");
        }
        value = value.stripTrailingZeros();
    }

    // exact, no rounding, so the checks can compare without losing anything
    public BigDecimal inKilograms() {
        if (unit == WeightUnit.LB) {
            return value.multiply(KG_PER_LB);
        }
        return value;
    }

    @Override
    public String toString() {
        return value.toPlainString() + " " + unit;
    }
}
