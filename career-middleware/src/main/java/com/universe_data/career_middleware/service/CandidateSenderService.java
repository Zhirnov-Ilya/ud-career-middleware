package com.universe_data.career_middleware.service;

import com.universe_data.career_middleware.client.MyTeamApiClient;
import com.universe_data.career_middleware.model.entity.CandidateResponse;
import com.universe_data.career_middleware.repository.CandidateResponseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@EnableScheduling
public class CandidateSenderService {

    @Autowired
    private CandidateResponseRepository repository;

    @Autowired
    private MyTeamApiClient myTeamApiClient;

    private static final int MAX_RETRIES = 5;

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void processQueue() {
        List<CandidateResponse> pendingResponses = repository.findByStatus("NEW");

        for (CandidateResponse response : pendingResponses) {
            try {
                sendToMyTeam(response);

                response.setStatus("SENT");
                response.setLastAttemptAt(LocalDateTime.now());
                repository.save(response);

            } catch (Exception e) {

                response.setRetryCount(response.getRetryCount() + 1);
                response.setLastAttemptAt(LocalDateTime.now());
                response.setErrorMessage(e.getMessage());

                if (response.getRetryCount() >= MAX_RETRIES) {
                    response.setStatus("FAILED");
                }

                repository.save(response);
            }
        }
    }

    private void sendToMyTeam(CandidateResponse response) throws Exception {

        String fullName = response.getFullName();
        String name = fullName;
        String lastName = "";

        int firstSpace = fullName.indexOf(' ');
        if (firstSpace > 0) {
            name = fullName.substring(0, firstSpace);
            lastName = fullName.substring(firstSpace + 1);
        }

        byte[] resumeFile = null;
        if (response.getResumeFilePath() != null) {
            Path filePath = Paths.get(response.getResumeFilePath());
            if (Files.exists(filePath)) {
                resumeFile = Files.readAllBytes(filePath);
            }
        }

        myTeamApiClient.sendCandidate(
                Integer.parseInt(response.getVacancyId()),
                name,
                lastName,
                response.getPhone(),
                response.getEmail(),
                resumeFile
        );
    }
}
