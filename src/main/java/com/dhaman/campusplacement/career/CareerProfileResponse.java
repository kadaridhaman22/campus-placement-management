package com.dhaman.campusplacement.career;

import java.time.LocalDateTime;

public record CareerProfileResponse(
        Long candidateId,
        String skills,
        String careerInterests,
        Double cgpa,
        Integer projectCount,
        Integer experienceMonths,
        Integer certificationCount,
        String resumeFileName,
        String resumeContentType,
        Long resumeSizeBytes,
        LocalDateTime resumeUploadedAt
) {
    static CareerProfileResponse from(CareerProfile profile) {
        return new CareerProfileResponse(profile.getCandidateId(), profile.getSkills(),
                profile.getCareerInterests(), profile.getCgpa(), profile.getProjectCount(),
                profile.getExperienceMonths(), profile.getCertificationCount(),
                profile.getResumeFileName(), profile.getResumeContentType(),
                profile.getResumeSizeBytes(), profile.getResumeUploadedAt());
    }
}
