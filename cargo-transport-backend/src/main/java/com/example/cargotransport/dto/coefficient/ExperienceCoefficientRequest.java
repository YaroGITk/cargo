package com.example.cargotransport.dto.coefficient;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ExperienceCoefficientRequest(
        @NotNull @Min(0) Integer minExperience,
        @NotNull @Min(0) Integer maxExperience,
        @NotNull @DecimalMin(value = "0.00") BigDecimal coefficient
) {
}
