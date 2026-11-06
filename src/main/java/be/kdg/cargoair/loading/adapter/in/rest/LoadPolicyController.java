package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.port.in.GetLoadPolicyQuery;
import be.kdg.cargoair.loading.port.in.UpdateLoadPolicyCommand;
import be.kdg.cargoair.loading.port.in.UpdateLoadPolicyUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/policy/loads")
@RequiredArgsConstructor
public class LoadPolicyController {

    private final GetLoadPolicyQuery getLoadPolicyQuery;
    private final UpdateLoadPolicyUseCase updateLoadPolicyUseCase;

    @PreAuthorize("hasAnyRole('flight_planner', 'load_planner', 'admin')")
    @GetMapping
    public LoadPolicyDto getPolicy() {
        return LoadPolicyDto.from(getLoadPolicyQuery.getLoadPolicy());
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping
    public LoadPolicyDto updatePolicy(@RequestBody LoadPolicyDto request) {
        UpdateLoadPolicyCommand command = new UpdateLoadPolicyCommand(request.windowOpeningMinutes(),
                request.windowClosingMinutes(), request.maxLateralDifferencePercent(), request.offloadingKind());
        return LoadPolicyDto.from(updateLoadPolicyUseCase.updateLoadPolicy(command));
    }
}
