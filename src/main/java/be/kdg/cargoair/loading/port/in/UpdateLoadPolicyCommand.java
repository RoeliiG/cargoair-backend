package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.checks.CheckKind;

import java.math.BigDecimal;

// the values are checked by LoadPolicy
public record UpdateLoadPolicyCommand(int windowOpeningMinutes, int windowClosingMinutes,
                                      BigDecimal maxLateralDifferencePercent, CheckKind offloadingKind) {
}
