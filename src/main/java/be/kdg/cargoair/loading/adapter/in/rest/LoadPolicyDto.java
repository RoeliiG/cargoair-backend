package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.LoadPolicy;
import be.kdg.cargoair.loading.domain.checks.CheckKind;

import java.math.BigDecimal;

// the same fields come in and go out, so one record for both
public record LoadPolicyDto(int windowOpeningMinutes, int windowClosingMinutes,
                            BigDecimal maxLateralDifferencePercent, CheckKind offloadingKind) {

    public static LoadPolicyDto from(LoadPolicy policy) {
        return new LoadPolicyDto((int) policy.windowOpening().toMinutes(), (int) policy.windowClosing().toMinutes(),
                policy.maxLateralDifferencePercent(), policy.offloadingKind());
    }
}
