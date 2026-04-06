package com.example.cargotransport.mapper;

import com.example.cargotransport.dto.client.ClientDto;
import com.example.cargotransport.entity.ClientEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientDto toDto(ClientEntity entity) {
        return new ClientDto(
                entity.getId(),
                entity.getName(),
                entity.getContactPerson(),
                entity.getPhone(),
                entity.isDeleted()
        );
    }
}
