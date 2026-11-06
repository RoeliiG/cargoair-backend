package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.DelayCode;
import be.kdg.cargoair.flights.domain.DelayId;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.port.in.ChangeDelayCommand;
import be.kdg.cargoair.flights.port.in.ChangeDelayUseCase;
import be.kdg.cargoair.flights.port.in.RegisterDelayCommand;
import be.kdg.cargoair.flights.port.in.RegisterDelayUseCase;
import be.kdg.cargoair.flights.port.in.RemoveDelayCommand;
import be.kdg.cargoair.flights.port.in.RemoveDelayUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/flights/{id}/delays")
@RequiredArgsConstructor
public class DelayController {

    private final RegisterDelayUseCase registerDelayUseCase;
    private final ChangeDelayUseCase changeDelayUseCase;
    private final RemoveDelayUseCase removeDelayUseCase;

    @PreAuthorize("hasRole('flight_planner')")
    @PostMapping
    public FlightResponse registerDelay(@PathVariable UUID id, @RequestBody RegisterDelayRequest request) {
        RegisterDelayCommand command = new RegisterDelayCommand(FlightId.of(id), request.kind(), request.minutes(),
                DelayCode.of(request.code()), request.description());
        Flight flight = registerDelayUseCase.registerDelay(command);

        return FlightResponse.from(flight);
    }

    @PreAuthorize("hasRole('flight_planner')")
    @PutMapping("/{delayId}")
    public FlightResponse changeDelay(@PathVariable UUID id, @PathVariable UUID delayId,
                                      @RequestBody ChangeDelayRequest request) {
        ChangeDelayCommand command = new ChangeDelayCommand(FlightId.of(id), DelayId.of(delayId), request.minutes(),
                request.description());
        Flight flight = changeDelayUseCase.changeDelay(command);

        return FlightResponse.from(flight);
    }

    @PreAuthorize("hasRole('flight_planner')")
    @DeleteMapping("/{delayId}")
    public FlightResponse removeDelay(@PathVariable UUID id, @PathVariable UUID delayId) {
        Flight flight = removeDelayUseCase.removeDelay(new RemoveDelayCommand(FlightId.of(id), DelayId.of(delayId)));

        return FlightResponse.from(flight);
    }
}
