package com.example.cargotransport.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "experience_coefficients")
public class ExperienceCoefficientEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "min_experience", nullable = false)
    private Integer minExperience;

    @Column(name = "max_experience", nullable = false)
    private Integer maxExperience;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal coefficient;
}
