package be.kdg.cargoair.flights.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface FlightPolicyJpaRepository extends JpaRepository<FlightPolicyJpaEntity, Integer> {
}
