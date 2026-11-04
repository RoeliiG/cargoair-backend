package be.kdg.cargoair.simulator;

import java.math.BigDecimal;
import java.time.LocalDate;

// one booked uld, the simulator turns the date into the day of the month like the real cargo feed
public record BookingRequest(String flightNumber, LocalDate scheduledDepartureDate, String departureAirport,
                             String uldCode, BigDecimal weight, String weightUnit, String destination) {
}
