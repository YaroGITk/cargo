package com.example.cargotransport.dto.coefficient;

import java.math.BigDecimal;

public record ExperienceCoefficientDto(
        Long id,
        Integer minExperience,
        Integer maxExperience,
        BigDecimal coefficient
) {
}
