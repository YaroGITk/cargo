package com.example.cargotransport.repository;

import com.example.cargotransport.entity.DriverEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<DriverEntity, Long> {

    List<DriverEntity> findAllByActiveTrueOrderByFullNameAsc();
}
