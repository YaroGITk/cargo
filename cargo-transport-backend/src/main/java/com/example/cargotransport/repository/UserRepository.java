package com.example.cargotransport.repository;

import com.example.cargotransport.entity.UserEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByLoginAndActiveTrue(String login);
}
