package com.example.cargotransport.mapper;

import com.example.cargotransport.dto.driver.DriverDto;
import com.example.cargotransport.entity.DriverEntity;
import org.springframework.stereotype.Component;

@Component
public class DriverMapper {

    public DriverDto toDto(DriverEntity entity) {
        return new DriverDto(entity.getId(), entity.getFullName(), entity.getExperienceYears(), entity.isActive());
    }
}
