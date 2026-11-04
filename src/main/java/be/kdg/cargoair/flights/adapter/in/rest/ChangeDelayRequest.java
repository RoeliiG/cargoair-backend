package be.kdg.cargoair.flights.adapter.in.rest;

public record ChangeDelayRequest(Integer minutes, String description) {

    public ChangeDelayRequest {
        if (minutes == null) {
            throw new IllegalArgumentException("minutes is required");
        }
    }
}
