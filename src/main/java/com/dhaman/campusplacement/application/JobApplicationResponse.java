package com.dhaman.campusplacement.application;

import java.time.LocalDateTime;

public record JobApplicationResponse(
        Long id,
        Long candidateId,
        String candidateName,
        Long jobId,
        String jobTitle,
        String company,
        ApplicationStatus status,
        LocalDateTime appliedAt
) {
    public static JobApplicationResponse from(JobApplication application) {
        return new JobApplicationResponse(
                application.getId(),
                application.getCandidate().getId(),
                application.getCandidate().getFullName(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany(),
                application.getStatus(),
                application.getAppliedAt()
        );
    }
}
