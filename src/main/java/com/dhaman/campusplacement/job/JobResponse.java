package com.dhaman.campusplacement.job;

import java.time.LocalDateTime;

public record JobResponse(
        Long id, String title, String company, String location,
        String description, String salaryRange, boolean active, LocalDateTime createdAt
) {
    public static JobResponse from(Job job) {
        return new JobResponse(job.getId(), job.getTitle(), job.getCompany(),
                job.getLocation(), job.getDescription(), job.getSalaryRange(),
                job.isActive(), job.getCreatedAt());
    }
}
