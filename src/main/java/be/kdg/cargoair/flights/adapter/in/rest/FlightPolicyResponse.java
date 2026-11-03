package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.FlightPolicy;

public record FlightPolicyResponse(long actualTimeToleranceMinutes, int retentionDays) {

    public static FlightPolicyResponse from(FlightPolicy policy) {
        return new FlightPolicyResponse(policy.actualTimeTolerance().toMinutes(), policy.retention().getDays());
    }
}
