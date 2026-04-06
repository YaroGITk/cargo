package com.example.cargotransport.repository;

import com.example.cargotransport.entity.ExperienceCoefficientEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExperienceCoefficientRepository extends JpaRepository<ExperienceCoefficientEntity, Long> {

    @Query("""
            select c from ExperienceCoefficientEntity c
            where c.minExperience <= :experience and c.maxExperience >= :experience
            """)
    List<ExperienceCoefficientEntity> findApplicable(@Param("experience") int experience);

    @Query("""
            select c from ExperienceCoefficientEntity c
            where c.id <> :currentId
              and c.minExperience <= :maxExperience
              and c.maxExperience >= :minExperience
            """)
    List<ExperienceCoefficientEntity> findConflicts(
            @Param("currentId") Long currentId,
            @Param("minExperience") int minExperience,
            @Param("maxExperience") int maxExperience);
}
