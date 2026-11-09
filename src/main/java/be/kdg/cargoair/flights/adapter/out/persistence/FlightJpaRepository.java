package be.kdg.cargoair.flights.adapter.out.persistence;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

interface FlightJpaRepository extends JpaRepository<FlightJpaEntity, UUID> {

    boolean existsByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);

    // the delays come in the same select, otherwise every flight in the list costs one extra query
    @EntityGraph(attributePaths = "delays")
    List<FlightJpaEntity> findByScheduledDepartureGreaterThanEqualAndScheduledDepartureLessThanOrderByScheduledDeparture(
            Instant from, Instant to);

    @EntityGraph(attributePaths = "delays")
    List<FlightJpaEntity> findByScheduledDepartureDateLessThanEqual(LocalDate date);
}
