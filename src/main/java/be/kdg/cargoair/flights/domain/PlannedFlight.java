package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.common.Airport;

import java.time.Instant;

// one flight of a schedule, Flight.create does the checks
public record PlannedFlight(String flightNumber,
                            Airport departureAirport,
                            Airport arrivalAirport,
                            String aircraftRegistration,
                            Instant std,
                            Instant sta) {
}
