package com.example.cargotransport.dto.transportation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TransportationCreateRequest(
        @NotNull Long clientId,
        @NotNull Long routeId,
        @NotNull LocalDate departureDate,
        @NotNull LocalDate arrivalDate,
        @NotEmpty List<@NotNull Long> driverIds,
        @NotNull @DecimalMin(value = "0.00") BigDecimal premium
) {
}
