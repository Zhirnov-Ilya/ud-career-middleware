package com.universe_data.career_middleware.service;

import com.universe_data.career_middleware.client.MyTeamApiClient;
import com.universe_data.career_middleware.model.dto.MyTeamVacancyDetail;
import com.universe_data.career_middleware.model.dto.MyTeamVacancyResponse;
import com.universe_data.career_middleware.model.entity.Vacancy;
import com.universe_data.career_middleware.repository.VacancyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VacancySyncService {

    @Autowired
    private MyTeamApiClient myTeamApiClient;

    @Autowired
    private VacancyRepository vacancyRepository;

    @Scheduled(fixedDelay = 900000) // 15 минут
    @Transactional
    public void syncVacancies() {
        System.out.println("Начинаю синхронизацию вакансий...");

        try {

            List<MyTeamVacancyResponse.Item> items = myTeamApiClient.getVacanciesList();

            for (MyTeamVacancyResponse.Item item : items) {
                try {
                    MyTeamVacancyDetail.Data detail = myTeamApiClient.getVacancyDetail(item.getId());

                    Vacancy vacancy = vacancyRepository.findByExternalId(item.getId())
                            .orElse(new Vacancy());

                    vacancy.setExternalId(detail.getId());
                    vacancy.setTitle(detail.getName());
                    vacancy.setDescription(detail.getDescription());
                    vacancy.setCity(detail.getLocation());
                    vacancy.setEmployment(detail.getEmployment());
                    vacancy.setDepartment(detail.getDepartment());
                    vacancy.setLocation(detail.getLocation());
                    vacancy.setIsActive(true);
                    vacancy.setLastSyncAt(LocalDateTime.now());

                    vacancyRepository.save(vacancy);

                    System.out.println("Синхронизирована вакансия: " + detail.getName());

                } catch (Exception e) {
                    System.err.println("Ошибка при загрузке деталей вакансии ID=" + item.getId() + ": " + e.getMessage());
                }
            }

            List<Integer> activeIds = items.stream()
                    .map(MyTeamVacancyResponse.Item::getId)
                    .collect(Collectors.toList());

            List<Vacancy> allVacancies = vacancyRepository.findAll();
            for (Vacancy vacancy : allVacancies) {
                if (!activeIds.contains(vacancy.getExternalId()) && vacancy.getIsActive()) {
                    vacancy.setIsActive(false);
                    vacancyRepository.save(vacancy);
                    System.out.println("Деактивирована вакансия: " + vacancy.getTitle());
                }
            }

            System.out.println("Синхронизация завершена");

        } catch (Exception e) {
            System.err.println("Ошибка синхронизации: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
