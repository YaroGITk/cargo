package com.example.cargotransport.dto.transportation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TransportationDto(
        Long id,
        String client,
        String route,
        List<String> drivers,
        LocalDate departureDate,
        LocalDate arrivalDate,
        BigDecimal premium
) {
}
