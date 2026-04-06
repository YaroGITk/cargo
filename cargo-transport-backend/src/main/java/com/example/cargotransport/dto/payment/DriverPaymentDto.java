package com.example.cargotransport.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DriverPaymentDto(
        Long id,
        Long transportationId,
        Long driverId,
        String driver,
        String client,
        String route,
        LocalDate departureDate,
        LocalDate arrivalDate,
        BigDecimal basePayment,
        BigDecimal experienceCoefficient,
        BigDecimal premium,
        BigDecimal autoCalculatedAmount,
        BigDecimal manualCorrectedAmount,
        BigDecimal finalAmount,
        boolean manualCorrection
) {
}
