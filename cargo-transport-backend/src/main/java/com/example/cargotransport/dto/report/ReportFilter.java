package com.example.cargotransport.dto.report;

import java.time.LocalDate;

public record ReportFilter(
        LocalDate dateFrom,
        LocalDate dateTo,
        Long clientId,
        Long driverId
) {
}
