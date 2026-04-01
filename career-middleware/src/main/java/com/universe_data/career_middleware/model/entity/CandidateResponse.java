package com.universe_data.career_middleware.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "candidate_responses")
public class CandidateResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Column(length = 1000)
    private String vacancyId;

    @Column(length = 1000)
    private String fullName;

    @Column(length = 1000)
    private String email;

    @Column(length = 1000)
    private String phone;

    @Column(length = 5000)
    private String coverLetter;

    @Column(length = 1000)
    private String status;

    @Column(length = 1000)
    private String errorMessage;

    @Column(length = 1000)
    private String resumeFilePath;

    private Integer retryCount;
    private LocalDateTime lastAttemptAt;


    public CandidateResponse() {}
}
