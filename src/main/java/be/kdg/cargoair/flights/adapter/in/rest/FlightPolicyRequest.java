package be.kdg.cargoair.flights.adapter.in.rest;

// a PUT replaces the whole policy, so both fields are required
public record FlightPolicyRequest(Integer actualTimeToleranceMinutes, Integer retentionDays) {

    public FlightPolicyRequest {
        if (actualTimeToleranceMinutes == null) {
            throw new IllegalArgumentException("actualTimeToleranceMinutes is required");
        }
        if (retentionDays == null) {
            throw new IllegalArgumentException("retentionDays is required");
        }
    }
}
