package be.kdg.cargoair.loading.adapter.out.persistence;

import be.kdg.cargoair.loading.domain.checks.CheckKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// one row with id 1, the defaults are inserted by the database script
@Entity
@Table(schema = "kdg_loading", name = "load_policy")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class LoadPolicyJpaEntity {

    static final int ID = 1;

    @Id
    private int id;

    @Column(nullable = false)
    private int windowOpeningMinutes;

    @Column(nullable = false)
    private int windowClosingMinutes;

    @Column(nullable = false)
    private BigDecimal maxLateralDifferencePercent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckKind offloadingKind;

    LoadPolicyJpaEntity(int windowOpeningMinutes, int windowClosingMinutes, BigDecimal maxLateralDifferencePercent,
                        CheckKind offloadingKind) {
        this.id = ID;
        this.windowOpeningMinutes = windowOpeningMinutes;
        this.windowClosingMinutes = windowClosingMinutes;
        this.maxLateralDifferencePercent = maxLateralDifferencePercent;
        this.offloadingKind = offloadingKind;
    }
}
