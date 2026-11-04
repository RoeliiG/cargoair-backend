package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightState;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// one row of the flight list, the delays are only in FlightResponse
public record FlightSummaryResponse(UUID id, String flightNumber, LocalDate scheduledDepartureDate,
                                    String departureAirport, String arrivalAirport, String aircraftRegistration,
                                    FlightState state, Instant std, Instant sta, Instant etd, Instant eta,
                                    Instant atd, Instant ata, boolean finalLoadReceived) {

    public static FlightSummaryResponse from(Flight flight) {
        return new FlightSummaryResponse(
                flight.getId().uuid(),
                flight.getKey().flightNumber(),
                flight.getKey().scheduledDepartureDate(),
                flight.getKey().departureAirport().code(),
                flight.getArrivalAirport().code(),
                flight.getAircraftRegistration(),
                flight.state(),
                flight.getDeparture().getScheduled(),
                flight.getArrival().getScheduled(),
                flight.estimatedDeparture(),
                flight.estimatedArrival(),
                flight.getDeparture().getActual(),
                flight.getArrival().getActual(),
                flight.isFinalLoadReceived());
    }
}
