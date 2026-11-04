package be.kdg.cargoair.loading.adapter.out.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(schema = "kdg_loading", name = "flight")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class LoadingFlightJpaEntity {

    @Id
    private UUID uuid;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private LocalDate scheduledDepartureDate;

    @Column(nullable = false)
    private String departureAirport;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false)
    private Instant scheduledDeparture;

    @Column(nullable = false)
    private Instant estimatedDeparture;

    @Column(nullable = false)
    private long lastAppliedSequence;

    @Column(nullable = false)
    private boolean departed;

    @Column(nullable = false)
    private boolean loadFinal;

    // two planners saving the same flight: the second save fails instead of overwriting the first
    @Version
    private Long version;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(schema = "kdg_loading", name = "uld", joinColumns = @JoinColumn(name = "flight_uuid"))
    private List<UldEmbeddable> ulds = new ArrayList<>();

    LoadingFlightJpaEntity(UUID uuid, String flightNumber, LocalDate scheduledDepartureDate,
                           String departureAirport, String destination, Instant scheduledDeparture,
                           Instant estimatedDeparture, long lastAppliedSequence, boolean departed,
                           boolean loadFinal, Long version, List<UldEmbeddable> ulds) {
        this.uuid = uuid;
        this.flightNumber = flightNumber;
        this.scheduledDepartureDate = scheduledDepartureDate;
        this.departureAirport = departureAirport;
        this.destination = destination;
        this.scheduledDeparture = scheduledDeparture;
        this.estimatedDeparture = estimatedDeparture;
        this.lastAppliedSequence = lastAppliedSequence;
        this.departed = departed;
        this.loadFinal = loadFinal;
        this.version = version;
        this.ulds = ulds;
    }
}
