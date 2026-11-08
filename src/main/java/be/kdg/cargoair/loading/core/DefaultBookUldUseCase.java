package be.kdg.cargoair.loading.core;

import be.kdg.cargoair.common.DayOfMonth;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.exceptions.FlightNotKnownException;
import be.kdg.cargoair.loading.port.in.BookUldCommand;
import be.kdg.cargoair.loading.port.in.BookUldUseCase;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightUpdatePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class DefaultBookUldUseCase implements BookUldUseCase {

    private final LoadingFlightLoadPort loadingFlightLoadPort;
    private final List<LoadingFlightUpdatePort> loadingFlightUpdatePorts;
    private final Clock clock;

    @Override
    @Transactional
    public void bookUld(BookUldCommand command) {
        LocalDate date = DayOfMonth.resolve(command.dayOfMonth(), LocalDate.now(clock));
        FlightKey key = new FlightKey(command.flightNumber(), date, command.departureAirport());
        // the FLM may still be on its way, so the message is retried
        Flight flight = loadingFlightLoadPort.loadByKey(key)
                .orElseThrow(() -> {
                    log.warn("Booking {} is for unknown flight {}, it is retried and then set aside",
                            command.messageId(), key);
                    return new FlightNotKnownException("Flight " + key + " not known");
                });

        if (!flight.book(command.code(), command.weight(), command.destination())) {
            log.info("Skipped booking {}: ULD {} is already booked on flight {}", command.messageId(),
                    command.code().code(), key);
            return;
        }
        loadingFlightUpdatePorts.forEach(port -> port.update(flight));
        log.info("Booked ULD {} ({}) on flight {} from message {}", command.code().code(), command.weight(), key,
                command.messageId());
    }
}
