package com.example.cargotransport.mapper;

import com.example.cargotransport.dto.route.ClientRouteDto;
import com.example.cargotransport.entity.ClientRouteEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientRouteMapper {

    public ClientRouteDto toDto(ClientRouteEntity entity) {
        return new ClientRouteDto(
                entity.getId(),
                entity.getClient().getId(),
                entity.getClient().getName(),
                entity.getRouteName(),
                entity.getDistance(),
                entity.getBasePayment(),
                entity.getStatus()
        );
    }
}
