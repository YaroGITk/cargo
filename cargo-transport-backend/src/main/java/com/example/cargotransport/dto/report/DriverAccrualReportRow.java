package com.example.cargotransport.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DriverAccrualReportRow(
        Long paymentId,
        String driver,
        String client,
        String route,
        LocalDate departureDate,
        BigDecimal basePayment,
        BigDecimal coefficient,
        BigDecimal premium,
        BigDecimal autoAmount,
        BigDecimal finalAmount,
        boolean manualCorrection
) {
}
