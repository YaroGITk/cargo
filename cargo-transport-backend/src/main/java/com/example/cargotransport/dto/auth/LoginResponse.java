package com.example.cargotransport.dto.auth;

public record LoginResponse(
        String token,
        String role,
        Long driverId
) {
}
