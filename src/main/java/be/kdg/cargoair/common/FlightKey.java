package be.kdg.cargoair.common;

import java.time.LocalDate;

// identifies a flight the way the schedule and cargo systems do
public record FlightKey(String flightNumber, LocalDate scheduledDepartureDate, Airport departureAirport) {

    public FlightKey {
        if (flightNumber == null || !flightNumber.matches("^[A-Z0-9]{2}\\d{1,4}[A-Z]?$")) {
            throw new IllegalArgumentException("Invalid flight number: " + flightNumber);
        }
        if (scheduledDepartureDate == null) {
            throw new IllegalArgumentException("Scheduled departure date must not be null");
        }
        if (departureAirport == null) {
            throw new IllegalArgumentException("Departure airport must not be null");
        }
    }

    // short form for logs and error messages, like HJ221/2026-11-09/BRU
    @Override
    public String toString() {
        return flightNumber + "/" + scheduledDepartureDate + "/" + departureAirport.code();
    }
}
