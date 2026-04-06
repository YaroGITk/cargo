package com.example.cargotransport.dto.payment;

import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public record DriverPaymentCorrectionRequest(
        @DecimalMin(value = "0.00") BigDecimal premium,
        @DecimalMin(value = "0.00") BigDecimal finalAmount
) {
}
