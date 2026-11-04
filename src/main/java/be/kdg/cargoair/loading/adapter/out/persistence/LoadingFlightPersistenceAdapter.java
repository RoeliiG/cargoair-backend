package be.kdg.cargoair.loading.adapter.out.persistence;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.loading.domain.Flight;
import be.kdg.cargoair.loading.domain.FlightId;
import be.kdg.cargoair.loading.domain.Uld;
import be.kdg.cargoair.loading.domain.UldCode;
import be.kdg.cargoair.loading.domain.Weight;
import be.kdg.cargoair.loading.domain.deck.Position;
import be.kdg.cargoair.loading.port.out.LoadingFlightLoadPort;
import be.kdg.cargoair.loading.port.out.LoadingFlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(1)
@RequiredArgsConstructor
class LoadingFlightPersistenceAdapter implements LoadingFlightLoadPort, LoadingFlightUpdatePort {

    private final LoadingFlightJpaRepository repository;

    @Override
    public Optional<Flight> loadById(FlightId id) {
        return repository.findById(id.uuid()).map(this::toDomain);
    }

    @Override
    public Optional<Flight> loadByKey(FlightKey key) {
        return repository.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                key.flightNumber(), key.scheduledDepartureDate(), key.departureAirport().code()).map(this::toDomain);
    }

    @Override
    public void update(Flight flight) {
        repository.save(toJpaEntity(flight));
    }

    @Override
    public void delete(Flight flight) {
        repository.deleteById(flight.getId().uuid());
    }

    private Flight toDomain(LoadingFlightJpaEntity entity) {
        List<Uld> ulds = new ArrayList<>();
        for (UldEmbeddable uld : entity.getUlds()) {
            Position position = uld.getPosition() == null ? null : new Position(uld.getPosition());
            ulds.add(new Uld(new UldCode(uld.getCode()), new Weight(uld.getWeight(), uld.getWeightUnit()),
                    new Airport(uld.getDestination()), position));
        }

        return Flight.restore(
                FlightId.of(entity.getUuid()),
                new FlightKey(entity.getFlightNumber(), entity.getScheduledDepartureDate(),
                        new Airport(entity.getDepartureAirport())),
                new Airport(entity.getDestination()),
                entity.getScheduledDeparture(),
                entity.getEstimatedDeparture(),
                entity.getLastAppliedSequence(),
                entity.isDeparted(),
                entity.isLoadFinal(),
                ulds,
                entity.getVersion());
    }

    private LoadingFlightJpaEntity toJpaEntity(Flight flight) {
        List<UldEmbeddable> ulds = new ArrayList<>();
        for (Uld uld : flight.getUlds()) {
            String position = uld.isPlaced() ? uld.position().code() : null;
            ulds.add(new UldEmbeddable(uld.code().code(), uld.weight().value(), uld.weight().unit(),
                    uld.destination().code(), position));
        }

        return new LoadingFlightJpaEntity(
                flight.getId().uuid(),
                flight.getKey().flightNumber(),
                flight.getKey().scheduledDepartureDate(),
                flight.getKey().departureAirport().code(),
                flight.getDestination().code(),
                flight.getScheduledDeparture(),
                flight.getEstimatedDeparture(),
                flight.getLastAppliedSequence(),
                flight.isDeparted(),
                flight.isLoadFinal(),
                flight.getVersion(),
                ulds);
    }
}
