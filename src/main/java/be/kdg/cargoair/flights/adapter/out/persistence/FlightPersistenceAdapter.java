package be.kdg.cargoair.flights.adapter.out.persistence;

import be.kdg.cargoair.common.Airport;
import be.kdg.cargoair.common.FlightKey;
import be.kdg.cargoair.flights.domain.Arrival;
import be.kdg.cargoair.flights.domain.Delay;
import be.kdg.cargoair.flights.domain.DelayId;
import be.kdg.cargoair.flights.domain.DelayKind;
import be.kdg.cargoair.flights.domain.Departure;
import be.kdg.cargoair.flights.domain.Flight;
import be.kdg.cargoair.flights.domain.FlightId;
import be.kdg.cargoair.flights.port.out.FlightLoadPort;
import be.kdg.cargoair.flights.port.out.FlightUpdatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(1)
@RequiredArgsConstructor
class FlightPersistenceAdapter implements FlightLoadPort, FlightUpdatePort {

    private final FlightJpaRepository repository;

    @Override
    public Optional<Flight> loadById(FlightId id) {
        return repository.findById(id.uuid()).map(this::toDomain);
    }

    @Override
    public Optional<Flight> loadByKey(FlightKey key) {
        return repository.findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                        key.flightNumber(), key.scheduledDepartureDate(), key.departureAirport().code())
                .map(this::toDomain);
    }

    @Override
    public boolean existsByKey(FlightKey key) {
        return repository.existsByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
                key.flightNumber(), key.scheduledDepartureDate(), key.departureAirport().code());
    }

    @Override
    public List<Flight> loadByDate(LocalDate scheduledDepartureDate) {
        return repository.findByScheduledDepartureDateOrderByScheduledDeparture(scheduledDepartureDate).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Flight> loadScheduledOnOrBefore(LocalDate date) {
        return repository.findByScheduledDepartureDateLessThanEqual(date).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void update(Flight flight) {
        repository.save(toJpaEntity(flight));
    }

    @Override
    public void delete(Flight flight) {
        repository.deleteById(flight.getId().uuid());
    }

    // the table has one list of delays, the domain keeps them in the departure or the arrival
    private Flight toDomain(FlightJpaEntity entity) {
        List<Delay> departureDelays = new ArrayList<>();
        List<Delay> arrivalDelays = new ArrayList<>();
        for (DelayEmbeddable delay : entity.getDelays()) {
            Delay restored = Delay.restore(DelayId.of(delay.getDelayId()), delay.getKind(), delay.getCode(),
                    delay.getMinutes(), delay.getDescription());
            if (delay.getKind() == DelayKind.DEPARTURE) {
                departureDelays.add(restored);
            } else {
                arrivalDelays.add(restored);
            }
        }

        return Flight.restore(
                FlightId.of(entity.getUuid()),
                new FlightKey(entity.getFlightNumber(), entity.getScheduledDepartureDate(),
                        new Airport(entity.getDepartureAirport())),
                new Airport(entity.getArrivalAirport()),
                entity.getAircraftRegistration(),
                new Departure(entity.getScheduledDeparture(), departureDelays, entity.getActualDeparture()),
                new Arrival(entity.getScheduledArrival(), arrivalDelays, entity.getActualArrival()),
                entity.isFinalLoadReceived(),
                entity.getSequence(),
                entity.getVersion());
    }

    private FlightJpaEntity toJpaEntity(Flight flight) {
        List<Delay> delays = new ArrayList<>(flight.getDeparture().getDelays());
        delays.addAll(flight.getArrival().getDelays());
        List<DelayEmbeddable> embeddables = new ArrayList<>();
        for (Delay delay : delays) {
            embeddables.add(new DelayEmbeddable(delay.getId().uuid(), delay.getKind(), delay.getCode(),
                    delay.getMinutes(), delay.getDescription()));
        }

        return new FlightJpaEntity(
                flight.getId().uuid(),
                flight.getKey().flightNumber(),
                flight.getKey().scheduledDepartureDate(),
                flight.getKey().departureAirport().code(),
                flight.getArrivalAirport().code(),
                flight.getAircraftRegistration(),
                flight.getDeparture().getScheduled(),
                flight.getArrival().getScheduled(),
                flight.getDeparture().getActual(),
                flight.getArrival().getActual(),
                flight.isFinalLoadReceived(),
                flight.getSequence(),
                flight.getVersion(),
                embeddables);
    }
}
