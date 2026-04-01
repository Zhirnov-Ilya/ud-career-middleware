package com.universe_data.career_middleware.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "vacancies")
@Getter
@Setter
public class Vacancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Integer externalId;

    private String title;

    @Column(length = 10000)
    private String description;

    private String city;
    private String employment;
    private String department;
    private String location;

    private Boolean isActive;

    private LocalDateTime lastSyncAt;

    public Vacancy() {}
}
