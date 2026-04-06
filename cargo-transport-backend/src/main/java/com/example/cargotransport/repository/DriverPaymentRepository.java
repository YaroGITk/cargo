package com.example.cargotransport.repository;

import com.example.cargotransport.entity.DriverPaymentEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverPaymentRepository extends JpaRepository<DriverPaymentEntity, Long> {

    List<DriverPaymentEntity> findAllByTransportationDepartureDateGreaterThanEqualAndTransportationArrivalDateLessThanEqualOrderByTransportationDepartureDateDescIdDesc(
            LocalDate dateFrom,
            LocalDate dateTo);

    List<DriverPaymentEntity> findAllByTransportationIdIn(List<Long> transportationIds);
}
