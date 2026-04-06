package com.example.cargotransport.dto.driver;

public record DriverDto(
        Long id,
        String fullName,
        Integer experienceYears,
        boolean active
) {
}
