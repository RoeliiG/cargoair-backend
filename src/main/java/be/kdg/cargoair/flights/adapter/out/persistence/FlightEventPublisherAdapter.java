package be.kdg.cargoair.flights.adapter.out.persistence;

import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// runs after the persistence adapter, the events go into the outbox in the same transaction
@Component
@Order(2)
@RequiredArgsConstructor
class FlightEventPublisherAdapter implements FlightUpdatePort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void update(Flight flight) {
        publishEvents(flight);
    }

    @Override
    public void delete(Flight flight) {
        publishEvents(flight);
    }

    private void publishEvents(Flight flight) {
        flight.getDomainEvents().forEach(applicationEventPublisher::publishEvent);
        flight.clearDomainEvents();
    }
}
