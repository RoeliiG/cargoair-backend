package be.kdg.cargoair.flights.adapter.out.persistence;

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
@Table(schema = "kdg_flights", name = "flight")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class FlightJpaEntity {

    @Id
    private UUID uuid;

    @Column(nullable = false)
    private String flightNumber;

    @Column(nullable = false)
    private LocalDate scheduledDepartureDate;

    @Column(nullable = false)
    private String departureAirport;

    @Column(nullable = false)
    private String arrivalAirport;

    @Column(nullable = false)
    private String aircraftRegistration;

    @Column(nullable = false)
    private Instant scheduledDeparture;

    @Column(nullable = false)
    private Instant scheduledArrival;

    private Instant actualDeparture;

    private Instant actualArrival;

    @Column(nullable = false)
    private boolean finalLoadReceived;

    @Column(nullable = false)
    private long sequence;

    // saving an older version fails, so two planners can not overwrite each other
    @Version
    private Long version;

    // departure and arrival delays in one table, the kind tells them apart
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(schema = "kdg_flights", name = "delay", joinColumns = @JoinColumn(name = "flight_uuid"))
    private List<DelayEmbeddable> delays = new ArrayList<>();

    FlightJpaEntity(UUID uuid, String flightNumber, LocalDate scheduledDepartureDate, String departureAirport,
                    String arrivalAirport, String aircraftRegistration, Instant scheduledDeparture,
                    Instant scheduledArrival, Instant actualDeparture, Instant actualArrival,
                    boolean finalLoadReceived, long sequence, Long version, List<DelayEmbeddable> delays) {
        this.uuid = uuid;
        this.flightNumber = flightNumber;
        this.scheduledDepartureDate = scheduledDepartureDate;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.aircraftRegistration = aircraftRegistration;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
        this.actualDeparture = actualDeparture;
        this.actualArrival = actualArrival;
        this.finalLoadReceived = finalLoadReceived;
        this.sequence = sequence;
        this.version = version;
        this.delays = delays;
    }
}
