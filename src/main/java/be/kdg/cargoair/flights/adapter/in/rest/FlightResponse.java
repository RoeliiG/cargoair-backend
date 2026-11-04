package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.Delay;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightState;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record FlightResponse(UUID id, String flightNumber, LocalDate scheduledDepartureDate,
                             String departureAirport, String arrivalAirport, String aircraftRegistration,
                             FlightState state, Instant std, Instant sta, Instant etd, Instant eta,
                             Instant atd, Instant ata, boolean finalLoadReceived, List<DelayResponse> delays) {

    public static FlightResponse from(Flight flight) {
        List<DelayResponse> delays = new ArrayList<>();
        for (Delay delay : flight.getDeparture().getDelays()) {
            delays.add(DelayResponse.from(delay));
        }
        for (Delay delay : flight.getArrival().getDelays()) {
            delays.add(DelayResponse.from(delay));
        }

        return new FlightResponse(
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
                flight.isFinalLoadReceived(),
                delays);
    }
}
