package com.example.cargotransport.repository;

import com.example.cargotransport.entity.ClientEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<ClientEntity, Long> {

    List<ClientEntity> findAllByDeletedFalseOrderByNameAsc();
}
