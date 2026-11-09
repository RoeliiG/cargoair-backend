package be.kdg.cargoair.flights.port.in;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightState;

import java.time.LocalDate;

// every field may be null: null means no filter, the date is a day in Brussels, a missing date means today
public record FlightFilter(String flightNumber, LocalDate date, Airport departureAirport, Airport arrivalAirport,
                           FlightState state) {

    // the date is already filtered in the database, the rest is checked here
    public boolean matches(Flight flight) {
        if (flightNumber != null && !flightNumber.equals(flight.getKey().flightNumber())) {
            return false;
        }
        if (departureAirport != null && !departureAirport.equals(flight.getKey().departureAirport())) {
            return false;
        }
        if (arrivalAirport != null && !arrivalAirport.equals(flight.getArrivalAirport())) {
            return false;
        }
        return state == null || state == flight.state();
    }
}
