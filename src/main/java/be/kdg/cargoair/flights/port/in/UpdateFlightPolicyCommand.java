package be.kdg.cargoair.flights.port.in;

// the values are checked by FlightPolicy
public record UpdateFlightPolicyCommand(int actualTimeToleranceMinutes, int retentionDays) {
}
