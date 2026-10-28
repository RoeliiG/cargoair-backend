package be.kdg.cargoair.flights.adapter.out.persistence;

import be.kdg.cargoair.flights.domain.DelayCode;
import be.kdg.cargoair.flights.domain.DelayKind;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class DelayEmbeddable {

    @Column(nullable = false)
    private UUID delayId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DelayKind kind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DelayCode code;

    @Column(nullable = false)
    private int minutes;

    @Column(nullable = false)
    private String description;

    DelayEmbeddable(UUID delayId, DelayKind kind, DelayCode code, int minutes, String description) {
        this.delayId = delayId;
        this.kind = kind;
        this.code = code;
        this.minutes = minutes;
        this.description = description;
    }
}
