package be.kdg.cargoair.loading.adapter.in.rest;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.deck.Position;
import be.kdg.cargoair.loading.port.in.CheckLoadQuery;
import be.kdg.cargoair.loading.port.in.DeclareFinalLoadCommand;
import be.kdg.cargoair.loading.port.in.DeclareFinalLoadUseCase;
import be.kdg.cargoair.loading.port.in.GetLoadPolicyQuery;
import be.kdg.cargoair.loading.port.in.GetLoadQuery;
import be.kdg.cargoair.loading.port.in.GivePositionCommand;
import be.kdg.cargoair.loading.port.in.GivePositionUseCase;
import be.kdg.cargoair.loading.port.in.TakeOffDeckUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

// every action answers with the whole load, so the planner always sees fresh checks
@RestController
@RequestMapping("/api/flights/{flightId}/load")
@RequiredArgsConstructor
public class LoadController {

    private final GetLoadQuery getLoadQuery;
    private final GivePositionUseCase givePositionUseCase;
    private final TakeOffDeckUseCase takeOffDeckUseCase;
    private final CheckLoadQuery checkLoadQuery;
    private final DeclareFinalLoadUseCase declareFinalLoadUseCase;
    private final GetLoadPolicyQuery getLoadPolicyQuery;
    private final Clock clock;

    @PreAuthorize("hasAnyRole('flight_planner', 'load_planner', 'admin')")
    @GetMapping
    public LoadResponse getLoad(@PathVariable UUID flightId) {
        return toResponse(getLoadQuery.getLoad(FlightId.of(flightId)));
    }

    @PreAuthorize("hasRole('load_planner')")
    @PutMapping("/ulds/{code}/position")
    public LoadResponse givePosition(@PathVariable UUID flightId, @PathVariable String code,
                                     @RequestBody PositionRequest request) {
        GivePositionCommand command = new GivePositionCommand(FlightId.of(flightId), new UldCode(code),
                new Position(request.position()));
        return toResponse(givePositionUseCase.givePosition(command));
    }

    @PreAuthorize("hasRole('load_planner')")
    @DeleteMapping("/ulds/{code}/position")
    public LoadResponse takeOffDeck(@PathVariable UUID flightId, @PathVariable String code) {
        return toResponse(takeOffDeckUseCase.takeOffDeck(FlightId.of(flightId), new UldCode(code)));
    }

    @PreAuthorize("hasRole('load_planner')")
    @PostMapping("/check")
    public LoadResponse checkLoad(@PathVariable UUID flightId) {
        return toResponse(checkLoadQuery.checkLoad(FlightId.of(flightId)));
    }

    @PreAuthorize("hasRole('load_planner')")
    @PostMapping("/final")
    public LoadResponse declareFinal(@PathVariable UUID flightId, @RequestBody FinalLoadRequest request) {
        DeclareFinalLoadCommand command = new DeclareFinalLoadCommand(FlightId.of(flightId),
                request.confirmedWarnings());
        return toResponse(declareFinalLoadUseCase.declareFinalLoad(command));
    }

    private LoadResponse toResponse(Flight flight) {
        return LoadResponse.from(flight, getLoadPolicyQuery.getLoadPolicy(), Instant.now(clock));
    }
}
