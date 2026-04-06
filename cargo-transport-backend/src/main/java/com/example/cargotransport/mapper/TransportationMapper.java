package com.example.cargotransport.mapper;

import com.example.cargotransport.dto.transportation.TransportationDto;
import com.example.cargotransport.entity.TransportationEntity;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TransportationMapper {

    public TransportationDto toDto(TransportationEntity entity, List<String> drivers) {
        return new TransportationDto(
                entity.getId(),
                entity.getClient().getName(),
                entity.getRoute().getRouteName(),
                drivers,
                entity.getDepartureDate(),
                entity.getArrivalDate(),
                entity.getPremium()
        );
    }
}
