package com.universe_data.career_middleware.controller;

import com.universe_data.career_middleware.client.MyTeamApiClient;
import com.universe_data.career_middleware.model.dto.MyTeamVacancyDetail;
import com.universe_data.career_middleware.model.dto.MyTeamVacancyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/api/vacancies")
public class VacancyController {

    @Autowired
    private MyTeamApiClient myTeamApiClient;

    @GetMapping
    public ResponseEntity<Map<String, List<MyTeamVacancyResponse.Item>>> getVacancies() {

        List<MyTeamVacancyResponse.Item> vacancies = myTeamApiClient.getVacanciesList();

        Map<String, List<MyTeamVacancyResponse.Item>> response = new HashMap<>();
        response.put("vacancies", vacancies);

        return ResponseEntity.ok(response);
    }
}
