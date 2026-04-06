package com.example.cargotransport.repository;

import com.example.cargotransport.entity.TransportationEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransportationRepository extends JpaRepository<TransportationEntity, Long> {

    List<TransportationEntity> findAllByOrderByDepartureDateDescIdDesc();

    List<TransportationEntity> findAllByDepartureDateGreaterThanEqualAndArrivalDateLessThanEqualOrderByDepartureDateDescIdDesc(
            LocalDate dateFrom,
            LocalDate dateTo);

    List<TransportationEntity> findAllByClientIdAndDepartureDateGreaterThanEqualAndArrivalDateLessThanEqualOrderByDepartureDateDescIdDesc(
            Long clientId,
            LocalDate dateFrom,
            LocalDate dateTo);

    @Query("""
            select distinct t from TransportationEntity t
            join TransportationDriverEntity td on td.transportation.id = t.id
            where td.driver.id = :driverId
              and t.departureDate >= :dateFrom
              and t.arrivalDate <= :dateTo
            order by t.departureDate desc, t.id desc
            """)
    List<TransportationEntity> findByDriverAndPeriod(
            @Param("driverId") Long driverId,
            @Param("dateFrom") LocalDate dateFrom,
            @Param("dateTo") LocalDate dateTo);
}
