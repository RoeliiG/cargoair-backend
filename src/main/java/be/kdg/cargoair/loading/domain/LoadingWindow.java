package be.kdg.cargoair.loading.domain;

import java.time.Instant;

// the period in which the load may change, the opening moment is included, the closing moment is not
public record LoadingWindow(Instant opens, Instant closes) {

    // a departure delay moves ETD, so only the closing moves with it
    public static LoadingWindow of(Instant std, Instant etd, LoadPolicy policy) {
        return new LoadingWindow(std.minus(policy.windowOpening()), etd.minus(policy.windowClosing()));
    }

    public boolean isOpenAt(Instant moment) {
        return !moment.isBefore(opens) && moment.isBefore(closes);
    }
}
