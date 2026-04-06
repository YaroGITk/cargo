package com.example.cargotransport.dto.driver;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DriverRequest(
        @NotBlank String fullName,
        @NotNull @Min(0) Integer experienceYears,
        @NotNull Boolean active
) {
}
