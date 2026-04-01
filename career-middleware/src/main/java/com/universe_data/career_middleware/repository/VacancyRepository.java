package com.universe_data.career_middleware.repository;

import com.universe_data.career_middleware.model.entity.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    Optional<Vacancy> findByExternalId(Integer externalId);
    List<Vacancy> findByIsActiveTrue();
}
