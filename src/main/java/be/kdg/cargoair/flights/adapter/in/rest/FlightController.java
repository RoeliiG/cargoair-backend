package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.domain.FlightState;
import be.kdg.cargoair.flights.port.in.FindFlightsQuery;
import be.kdg.cargoair.flights.port.in.FlightFilter;
import be.kdg.cargoair.flights.port.in.GetFlightQuery;
import be.kdg.cargoair.flights.port.in.RecordActualArrivalUseCase;
import be.kdg.cargoair.flights.port.in.RecordActualDepartureUseCase;
import be.kdg.cargoair.flights.port.in.RecordActualTimeCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FindFlightsQuery findFlightsQuery;
    private final GetFlightQuery getFlightQuery;
    private final RecordActualDepartureUseCase recordActualDepartureUseCase;
    private final RecordActualArrivalUseCase recordActualArrivalUseCase;

    // the date is a day in Brussels, without a date the flights of today are listed
    @PreAuthorize("hasAnyRole('flight_planner', 'load_planner', 'admin')")
    @GetMapping
    public List<FlightSummaryResponse> findFlights(
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) String departureAirport,
            @RequestParam(required = false) String arrivalAirport,
            @RequestParam(required = false) FlightState state) {
        FlightFilter filter = new FlightFilter(flightNumber, date, toAirport(departureAirport),
                toAirport(arrivalAirport), state);

        return findFlightsQuery.findFlights(filter).stream()
                .map(FlightSummaryResponse::from)
                .toList();
    }

    @PreAuthorize("hasAnyRole('flight_planner', 'load_planner', 'admin')")
    @GetMapping("/{id}")
    public FlightResponse getFlight(@PathVariable UUID id) {
        Flight flight = getFlightQuery.getFlight(FlightId.of(id));

        return FlightResponse.from(flight);
    }

    @PreAuthorize("hasRole('flight_planner')")
    @PostMapping("/{id}/actual-departure")
    public FlightResponse recordActualDeparture(@PathVariable UUID id, @RequestBody ActualDepartureRequest request) {
        RecordActualTimeCommand command = new RecordActualTimeCommand(FlightId.of(id), request.atd());
        Flight flight = recordActualDepartureUseCase.recordActualDeparture(command);

        return FlightResponse.from(flight);
    }

    @PreAuthorize("hasRole('flight_planner')")
    @PostMapping("/{id}/actual-arrival")
    public FlightResponse recordActualArrival(@PathVariable UUID id, @RequestBody ActualArrivalRequest request) {
        RecordActualTimeCommand command = new RecordActualTimeCommand(FlightId.of(id), request.ata());
        Flight flight = recordActualArrivalUseCase.recordActualArrival(command);

        return FlightResponse.from(flight);
    }

    private Airport toAirport(String code) {
        return code == null ? null : new Airport(code);
    }
}
