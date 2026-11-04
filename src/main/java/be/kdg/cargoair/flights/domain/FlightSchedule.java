package be.kdg.cargoair.flights.domain;

import be.kdg.cargoair.common.Airport;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

// a schedule message: the same flight on some weekdays in a period, all times in UTC
public record FlightSchedule(LocalDate periodFrom,
                             LocalDate periodTo,
                             List<DayOfWeek> weekdays,
                             LocalTime departureTime,
                             LocalTime arrivalTime,
                             String flightNumber,
                             Airport departureAirport,
                             Airport arrivalAirport,
                             String aircraftRegistration) {

    public FlightSchedule {
        if (periodFrom == null || periodTo == null) {
            throw new IllegalArgumentException("Period must not be null");
        }
        if (periodTo.isBefore(periodFrom)) {
            throw new IllegalArgumentException("Period ends before it starts: " + periodFrom + " - " + periodTo);
        }
        // a typo in the year would otherwise create thousands of flights
        if (periodTo.isAfter(periodFrom.plusYears(1))) {
            throw new IllegalArgumentException("Period is longer than one year: " + periodFrom + " - " + periodTo);
        }
        if (weekdays == null || weekdays.isEmpty()) {
            throw new IllegalArgumentException("Schedule needs at least one weekday");
        }
        if (departureTime == null || arrivalTime == null) {
            throw new IllegalArgumentException("Departure and arrival time must not be null");
        }
        // the format of the flight number is checked by FlightKey when the flight is created
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException("Flight number must not be blank");
        }
        if (departureAirport == null || arrivalAirport == null) {
            throw new IllegalArgumentException("Departure and arrival airport must not be null");
        }
        if (departureAirport.equals(arrivalAirport)) {
            throw new IllegalArgumentException("Departure and arrival airport must differ: " + departureAirport.code());
        }
        // the format of the registration is checked by Flight when the flight is created
        if (aircraftRegistration == null || aircraftRegistration.isBlank()) {
            throw new IllegalArgumentException("Aircraft registration must not be blank");
        }
        weekdays = List.copyOf(weekdays);
    }

    public List<PlannedFlight> plannedFlights() {
        List<PlannedFlight> flights = new ArrayList<>();
        for (LocalDate date = periodFrom; !date.isAfter(periodTo); date = date.plusDays(1)) {
            if (weekdays.contains(date.getDayOfWeek())) {
                flights.add(plannedFlightOn(date));
            }
        }

        return flights;
    }

    private PlannedFlight plannedFlightOn(LocalDate date) {
        Instant std = date.atTime(departureTime).toInstant(ZoneOffset.UTC);
        // an arrival time at or before the departure time is on the next day
        LocalDate arrivalDate = arrivalTime.isAfter(departureTime) ? date : date.plusDays(1);
        Instant sta = arrivalDate.atTime(arrivalTime).toInstant(ZoneOffset.UTC);

        return new PlannedFlight(flightNumber, departureAirport, arrivalAirport, aircraftRegistration, std, sta);
    }
}
