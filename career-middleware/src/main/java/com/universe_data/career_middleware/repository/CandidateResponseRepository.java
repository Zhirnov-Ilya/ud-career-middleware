package com.universe_data.career_middleware.repository;

import com.universe_data.career_middleware.model.entity.CandidateResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateResponseRepository extends JpaRepository<CandidateResponse, Long> {
    List<CandidateResponse> findByStatus(String status);
}
