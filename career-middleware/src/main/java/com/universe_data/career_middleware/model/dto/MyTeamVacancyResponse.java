package com.universe_data.career_middleware.model.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class MyTeamVacancyResponse {
    private Data data;

    @Getter
    @Setter
    public static class Data {
        private List<Item> items;
    }

    @Getter
    @Setter
    public static class Item {
        private Integer id;
        private String name;
        private String employment;
        private String department;
        private String location;
        private Boolean authResponded;
    }
}
