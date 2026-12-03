package com.dhaman.campusplacement.career;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/career/profiles")
public class CareerProfileController {
    private final CareerProfileService careerProfileService;

    public CareerProfileController(CareerProfileService careerProfileService) {
        this.careerProfileService = careerProfileService;
    }

    @PutMapping("/{candidateId}")
    public CareerProfileResponse saveProfile(@PathVariable Long candidateId,
                                             @Valid @RequestBody CareerProfileRequest request) {
        return careerProfileService.saveProfile(candidateId, request);
    }

    @GetMapping("/{candidateId}")
    public CareerProfileResponse getProfile(@PathVariable Long candidateId) {
        return careerProfileService.getProfile(candidateId);
    }

    @PostMapping(value = "/{candidateId}/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeUploadResponse uploadResume(@PathVariable Long candidateId,
                                             @RequestParam("file") MultipartFile file) {
        return careerProfileService.uploadResume(candidateId, file);
    }

    @DeleteMapping("/{candidateId}/resume")
    public ResponseEntity<Void> deleteResume(@PathVariable Long candidateId) {
        careerProfileService.deleteResume(candidateId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{candidateId}/score")
    public ReadinessScoreResponse getReadinessScore(@PathVariable Long candidateId) {
        return careerProfileService.getReadinessScore(candidateId);
    }
}