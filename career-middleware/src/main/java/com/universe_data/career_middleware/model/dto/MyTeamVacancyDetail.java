package com.universe_data.career_middleware.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MyTeamVacancyDetail {
    private Data data;

    @Getter
    @Setter
    public static class Data {
        private Integer id;
        private String name;
        private String description;
        private String employment;
        private String department;
        private String location;
    }
}