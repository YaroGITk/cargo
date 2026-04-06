package com.example.cargotransport.repository;

import com.example.cargotransport.entity.TransportationDriverEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportationDriverRepository extends JpaRepository<TransportationDriverEntity, Long> {

    List<TransportationDriverEntity> findAllByTransportationId(Long transportationId);

    List<TransportationDriverEntity> findAllByTransportationIdIn(List<Long> transportationIds);

    List<TransportationDriverEntity> findAllByDriverId(Long driverId);
}
