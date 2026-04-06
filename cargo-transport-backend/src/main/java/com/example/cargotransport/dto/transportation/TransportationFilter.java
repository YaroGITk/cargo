package com.example.cargotransport.dto.transportation;

import java.time.LocalDate;

public record TransportationFilter(
        LocalDate dateFrom,
        LocalDate dateTo,
        Long clientId,
        Long driverId,
        int page,
        int size
) {
}
