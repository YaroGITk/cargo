package com.example.cargotransport.dto.route;

import com.example.cargotransport.entity.enums.RouteStatus;
import java.math.BigDecimal;

public record ClientRouteDto(
        Long id,
        Long clientId,
        String clientName,
        String routeName,
        BigDecimal distance,
        BigDecimal basePayment,
        RouteStatus status
) {
}
