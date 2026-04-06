package com.example.cargotransport.dto.client;

public record ClientDto(
        Long id,
        String name,
        String contactPerson,
        String phone,
        boolean deleted
) {
}
