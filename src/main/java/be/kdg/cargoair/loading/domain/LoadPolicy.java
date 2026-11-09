package be.kdg.cargoair.loading.domain;

import be.kdg.cargoair.loading.domain.checks.CheckKind;

import java.math.BigDecimal;
import java.time.Duration;

// settings the admin can change, read again every time a rule needs them
public record LoadPolicy(Duration windowOpening,
                         Duration windowClosing,
                         BigDecimal maxLateralDifferencePercent,
                         CheckKind offloadingKind) {

    // the column is NUMERIC(5, 2)
    private static final BigDecimal MAX_PERCENT = new BigDecimal("999.99");

    public LoadPolicy {
        if (windowOpening == null || windowOpening.isNegative()) {
            throw new IllegalArgumentException("Window opening must be 0 minutes or more before STD");
        }
        if (windowClosing == null || windowClosing.isNegative()) {
            throw new IllegalArgumentException("Window closing must be 0 minutes or more before ETD");
        }
        if (windowOpening.compareTo(windowClosing) <= 0) {
            throw new IllegalArgumentException("Window must open earlier than it closes, opening "
                    + windowOpening.toMinutes() + " min, closing " + windowClosing.toMinutes() + " min");
        }
        if (maxLateralDifferencePercent == null || maxLateralDifferencePercent.signum() < 0) {
            throw new IllegalArgumentException("Max lateral difference must be 0% or more");
        }
        if (maxLateralDifferencePercent.compareTo(MAX_PERCENT) > 0
                || maxLateralDifferencePercent.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Max lateral difference must be at most 999.99% with at most 2 decimals");
        }
        if (offloadingKind == null) {
            throw new IllegalArgumentException("Offloading kind must not be null");
        }
    }
}
