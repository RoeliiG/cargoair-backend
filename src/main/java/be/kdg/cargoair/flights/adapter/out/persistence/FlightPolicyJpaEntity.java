package be.kdg.cargoair.flights.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// one row with id 1, the defaults are inserted by the database script
@Entity
@Table(schema = "kdg_flights", name = "flight_policy")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class FlightPolicyJpaEntity {

    static final int ID = 1;

    @Id
    private int id;

    @Column(nullable = false)
    private int actualTimeToleranceMinutes;

    @Column(nullable = false)
    private int retentionDays;

    FlightPolicyJpaEntity(int actualTimeToleranceMinutes, int retentionDays) {
        this.id = ID;
        this.actualTimeToleranceMinutes = actualTimeToleranceMinutes;
        this.retentionDays = retentionDays;
    }
}
