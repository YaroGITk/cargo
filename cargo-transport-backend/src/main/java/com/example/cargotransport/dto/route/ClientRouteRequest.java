package com.example.cargotransport.dto.route;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ClientRouteRequest(
        @NotNull Long clientId,
        @NotBlank String routeName,
        @NotNull @DecimalMin(value = "0.00") BigDecimal distance,
        @NotNull @DecimalMin(value = "0.00") BigDecimal basePayment
) {
}
