package com.example.cargotransport.mapper;

import com.example.cargotransport.dto.coefficient.ExperienceCoefficientDto;
import com.example.cargotransport.entity.ExperienceCoefficientEntity;
import org.springframework.stereotype.Component;

@Component
public class ExperienceCoefficientMapper {

    public ExperienceCoefficientDto toDto(ExperienceCoefficientEntity entity) {
        return new ExperienceCoefficientDto(
                entity.getId(),
                entity.getMinExperience(),
                entity.getMaxExperience(),
                entity.getCoefficient()
        );
    }
}
