package com.dhaman.campusplacement.career;

import com.dhaman.campusplacement.candidate.CandidateRepository;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CareerProfileService {
    private final CareerProfileRepository profileRepository;
    private final CandidateRepository candidateRepository;
    private final ResumeExtractionService extractionService;
    private final ReadinessScoringService scoringService;

    public CareerProfileService(CareerProfileRepository profileRepository,
                                CandidateRepository candidateRepository,
                                ResumeExtractionService extractionService,
                                ReadinessScoringService scoringService) {
        this.profileRepository = profileRepository;
        this.candidateRepository = candidateRepository;
        this.extractionService = extractionService;
        this.scoringService = scoringService;
    }

    @Transactional
    public CareerProfileResponse saveProfile(Long candidateId, CareerProfileRequest request) {
        requireCandidate(candidateId);
        CareerProfile profile = profileRepository.findByCandidateId(candidateId)
                .orElseGet(() -> new CareerProfile(candidateId, request.skills(), request.careerInterests(),
                        request.cgpa(), request.projectCount(), request.experienceMonths(), request.certificationCount()));
        profile.update(request.skills(), request.careerInterests(), request.cgpa(),
                request.projectCount(), request.experienceMonths(), request.certificationCount());
        return CareerProfileResponse.from(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public CareerProfileResponse getProfile(Long candidateId) {
        return CareerProfileResponse.from(findProfile(candidateId));
    }

    @Transactional
    public ResumeUploadResponse uploadResume(Long candidateId, MultipartFile file) {
        requireCandidate(candidateId);
        CareerProfile profile = profileRepository.findByCandidateId(candidateId)
                .orElseThrow(() -> new IllegalStateException("Create the student's career profile before uploading a resume."));
        ResumeExtractionService.ExtractedResume extracted = extractionService.extract(file);
        profile.attachResume(extracted.fileName(), extracted.contentType(), extracted.sizeBytes(), extracted.text());
        CareerProfile saved = profileRepository.save(profile);
        String normalized = extracted.text().toLowerCase(Locale.ROOT);
        List<String> sections = new ArrayList<>();
        for (String section : List.of("education", "skills", "projects", "experience", "certifications")) {
            if (normalized.contains(section)) sections.add(section);
        }
        int wordCount = extracted.text().trim().split("\\s+").length;
        return new ResumeUploadResponse(candidateId, saved.getResumeFileName(), saved.getResumeContentType(),
                saved.getResumeSizeBytes(), wordCount, sections, saved.getResumeUploadedAt(),
                "Resume text extracted. Review your profile details before relying on the readiness score.");
    }

    @Transactional
    public void deleteResume(Long candidateId) {
        CareerProfile profile = findProfile(candidateId);
        profile.clearResume();
        profileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public ReadinessScoreResponse getReadinessScore(Long candidateId) {
        return scoringService.calculate(findProfile(candidateId));
    }

    private CareerProfile findProfile(Long candidateId) {
        requireCandidate(candidateId);
        return profileRepository.findByCandidateId(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Career profile", candidateId));
    }

    private void requireCandidate(Long candidateId) {
        if (!candidateRepository.existsById(candidateId)) {
            throw new ResourceNotFoundException("Candidate", candidateId);
        }
    }
}