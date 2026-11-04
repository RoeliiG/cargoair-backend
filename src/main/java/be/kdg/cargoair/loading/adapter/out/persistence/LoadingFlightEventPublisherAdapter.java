package be.kdg.cargoair.loading.adapter.out.persistence;

import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.port.out.LoadingFlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// runs after the persistence adapter, the CPM goes into the outbox in the same transaction
@Component
@Order(2)
@RequiredArgsConstructor
class LoadingFlightEventPublisherAdapter implements LoadingFlightUpdatePort {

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
