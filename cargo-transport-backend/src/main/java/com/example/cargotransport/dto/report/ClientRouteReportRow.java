package com.example.cargotransport.dto.report;

import java.math.BigDecimal;

public record ClientRouteReportRow(
        Long routeId,
        String client,
        String route,
        BigDecimal distance,
        BigDecimal basePayment,
        String status
) {
}
