package be.kdg.cargoair.flights.adapter.in.rest;

import be.kdg.cargoair.flights.domain.DelayCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

// the codes never change at runtime, so no use case is needed to read them
@RestController
@RequestMapping("/api/delay-codes")
public class DelayCodeController {

    @PreAuthorize("hasAnyRole('flight_planner', 'load_planner', 'admin')")
    @GetMapping
    public List<DelayCodeResponse> getDelayCodes() {
        return Arrays.stream(DelayCode.values())
                .map(DelayCodeResponse::from)
                .toList();
    }
}
