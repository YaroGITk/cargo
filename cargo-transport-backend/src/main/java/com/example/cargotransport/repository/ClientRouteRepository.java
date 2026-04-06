package com.example.cargotransport.repository;

import com.example.cargotransport.entity.ClientRouteEntity;
import com.example.cargotransport.entity.enums.RouteStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRouteRepository extends JpaRepository<ClientRouteEntity, Long> {

    List<ClientRouteEntity> findAllByClientIdOrderByRouteNameAsc(Long clientId);

    List<ClientRouteEntity> findAllByClientIdAndStatusOrderByRouteNameAsc(Long clientId, RouteStatus status);
}
