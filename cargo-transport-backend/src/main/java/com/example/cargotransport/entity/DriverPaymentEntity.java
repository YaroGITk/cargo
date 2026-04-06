package com.example.cargotransport.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "driver_payments")
public class DriverPaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportation_id", nullable = false)
    private TransportationEntity transportation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private DriverEntity driver;

    @Column(name = "base_payment", nullable = false, precision = 14, scale = 2)
    private BigDecimal basePayment;

    @Column(name = "experience_coefficient", nullable = false, precision = 10, scale = 4)
    private BigDecimal experienceCoefficient;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal premium;

    @Column(name = "auto_calculated_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal autoCalculatedAmount;

    @Column(name = "manual_corrected_amount", precision = 14, scale = 2)
    private BigDecimal manualCorrectedAmount;

    @Column(name = "final_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal finalAmount;

    @Column(name = "is_manual_correction", nullable = false)
    private boolean manualCorrection;

    @Column(name = "calculated_at", nullable = false)
    private OffsetDateTime calculatedAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
