package com.example.cargotransport.dto.client;

import jakarta.validation.constraints.NotBlank;

public record ClientRequest(
        @NotBlank String name,
        @NotBlank String contactPerson,
        @NotBlank String phone
) {
}
