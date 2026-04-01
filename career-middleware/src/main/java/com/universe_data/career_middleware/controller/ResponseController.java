package com.universe_data.career_middleware.controller;

import com.universe_data.career_middleware.model.dto.CandidateRequest;
import com.universe_data.career_middleware.model.entity.CandidateResponse;
import com.universe_data.career_middleware.repository.CandidateResponseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@RestController
@RequestMapping("/api/responses")
public class ResponseController {

    @Autowired
    private CandidateResponseRepository repository;

    @Value("${upload.dir}")
    private String uploadDir;

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Map<String, String>> submitResponse(
            @RequestParam("vacancyId") String vacancyId,
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam(value = "coverLetter", required = false) String coverLetter,
            @RequestParam(value = "resume", required = false) MultipartFile resumeFile){

        CandidateResponse response = new CandidateResponse();
        response.setVacancyId(vacancyId);
        response.setFullName(fullName);
        response.setEmail(email);
        response.setPhone(phone);
        response.setCoverLetter(coverLetter);
        response.setStatus("NEW");
        response.setRetryCount(0);
        response.setCreatedAt(LocalDateTime.now());

        if (resumeFile != null && !resumeFile.isEmpty()) {
            try {
                String filename = UUID.randomUUID().toString() + "_" + resumeFile.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path filePath = uploadPath.resolve(filename);
                resumeFile.transferTo(filePath.toFile());
                response.setResumeFilePath(filePath.toString());
            } catch (IOException e) {
                e.printStackTrace();
                Map<String, String> error = new HashMap<>();
                error.put("message", "Ошибка сохранения файла");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
        }

        repository.save(response);

        Map<String,String> result = new HashMap<>();
        result.put("message", "Отклик принят");
        result.put("id", response.getId().toString());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
    }
}
