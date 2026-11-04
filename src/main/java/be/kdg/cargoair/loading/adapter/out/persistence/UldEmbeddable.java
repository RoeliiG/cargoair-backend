package be.kdg.cargoair.loading.adapter.out.persistence;

import be.kdg.cargoair.loading.domain.WeightUnit;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class UldEmbeddable {

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private BigDecimal weight;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WeightUnit weightUnit;

    @Column(nullable = false)
    private String destination;

    // null while the uld is not on the deck
    private String position;

    UldEmbeddable(String code, BigDecimal weight, WeightUnit weightUnit, String destination, String position) {
        this.code = code;
        this.weight = weight;
        this.weightUnit = weightUnit;
        this.destination = destination;
        this.position = position;
    }
}
