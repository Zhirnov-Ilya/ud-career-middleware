package com.universe_data.career_middleware.client;

import com.universe_data.career_middleware.model.dto.MyTeamVacancyDetail;
import com.universe_data.career_middleware.model.dto.MyTeamVacancyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class MyTeamApiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String apiKey;

    public MyTeamApiClient(
            @Value("${myteam.api.base-url}") String baseUrl,
            @Value("${myteam.api.api-key}") String apiKey) {
        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }


    public void sendCandidate(Integer vacancyId, String name, String lastName,
                              String phone, String email, byte[] resumeFile) {
        String url = baseUrl + "/api/recruitment/careers/request";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("Authorization", "Bearer "+apiKey);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("vacancy", vacancyId);
        body.add("name", name);
        body.add("last_name", lastName);
        body.add("phone", phone);
        body.add("email", email);

        if (resumeFile != null) {
            ByteArrayResource resource = new ByteArrayResource(resumeFile) {
                @Override
                public String getFilename() {
                    return "resume.pdf";
                }
            };
            body.add("resume", resource);
        }else {
            System.out.println("Файл не передан, resumeFile = null");
        }

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, requestEntity, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Ошибка при отправке в АТС: " + response.getStatusCode());
        }
    }


    public List<MyTeamVacancyResponse.Item> getVacanciesList() {
        String url = baseUrl + "/api/recruitment/careers";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<MyTeamVacancyResponse> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, MyTeamVacancyResponse.class);

        return response.getBody().getData().getItems();
    }

    public MyTeamVacancyDetail.Data getVacancyDetail(Integer vacancyId) {
        String url = baseUrl + "/api/recruitment/careers/" + vacancyId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<MyTeamVacancyDetail> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, MyTeamVacancyDetail.class);

        return response.getBody().getData();
    }
}