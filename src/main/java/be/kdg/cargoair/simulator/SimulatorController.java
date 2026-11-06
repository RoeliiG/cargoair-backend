package be.kdg.cargoair.simulator;

import be.kdg.cargoair.common.messages.ScheduleMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// no checks here on purpose: an invalid schedule must reach flight planning, so a refusal can be shown
@RestController
@Profile("dev")
@RequestMapping("/api/simulator")
@RequiredArgsConstructor
public class SimulatorController {

    private final SimulatorPublisher simulatorPublisher;

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/schedules")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void simulateSchedules(@RequestBody List<ScheduleRequest> requests) {
        for (ScheduleRequest request : requests) {
            simulatorPublisher.sendSchedule(new ScheduleMessage(request.periodFrom(), request.periodTo(),
                    request.weekdays(), request.departureTime(), request.arrivalTime(), request.flightNumber(),
                    request.departureAirport(), request.arrivalAirport(), request.aircraftRegistration()));
        }
    }
}
