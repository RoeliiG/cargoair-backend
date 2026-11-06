package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.FlightPolicy;
import be.kdg.cargoair.flights.port.in.GetFlightPolicyQuery;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyCommand;
import be.kdg.cargoair.flights.port.in.UpdateFlightPolicyUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/policy/flights")
@RequiredArgsConstructor
public class FlightPolicyController {

    private final GetFlightPolicyQuery getFlightPolicyQuery;
    private final UpdateFlightPolicyUseCase updateFlightPolicyUseCase;

    @PreAuthorize("hasAnyRole('flight_planner', 'load_planner', 'admin')")
    @GetMapping
    public FlightPolicyResponse getFlightPolicy() {
        return FlightPolicyResponse.from(getFlightPolicyQuery.getFlightPolicy());
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping
    public FlightPolicyResponse updateFlightPolicy(@RequestBody FlightPolicyRequest request) {
        UpdateFlightPolicyCommand command = new UpdateFlightPolicyCommand(request.actualTimeToleranceMinutes(),
                request.retentionDays());
        FlightPolicy policy = updateFlightPolicyUseCase.updateFlightPolicy(command);

        return FlightPolicyResponse.from(policy);
    }
}
