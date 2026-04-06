package com.example.cargotransport.mapper;

import com.example.cargotransport.dto.payment.DriverPaymentDto;
import com.example.cargotransport.entity.DriverPaymentEntity;
import org.springframework.stereotype.Component;

@Component
public class DriverPaymentMapper {

    public DriverPaymentDto toDto(DriverPaymentEntity entity) {
        return new DriverPaymentDto(
                entity.getId(),
                entity.getTransportation().getId(),
                entity.getDriver().getId(),
                entity.getDriver().getFullName(),
                entity.getTransportation().getClient().getName(),
                entity.getTransportation().getRoute().getRouteName(),
                entity.getTransportation().getDepartureDate(),
                entity.getTransportation().getArrivalDate(),
                entity.getBasePayment(),
                entity.getExperienceCoefficient(),
                entity.getPremium(),
                entity.getAutoCalculatedAmount(),
                entity.getManualCorrectedAmount(),
                entity.getFinalAmount(),
                entity.isManualCorrection()
        );
    }
}
