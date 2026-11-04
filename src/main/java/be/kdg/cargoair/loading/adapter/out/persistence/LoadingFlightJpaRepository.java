package be.kdg.cargoair.loading.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

interface LoadingFlightJpaRepository extends JpaRepository<LoadingFlightJpaEntity, UUID> {

    Optional<LoadingFlightJpaEntity> findByFlightNumberAndScheduledDepartureDateAndDepartureAirport(
            String flightNumber, LocalDate scheduledDepartureDate, String departureAirport);
}
