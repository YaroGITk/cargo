package com.example.cargotransport.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransportationReportRow(
        Long transportationId,
        String client,
        String route,
        String drivers,
        LocalDate departureDate,
        LocalDate arrivalDate,
        BigDecimal premium
) {
}
