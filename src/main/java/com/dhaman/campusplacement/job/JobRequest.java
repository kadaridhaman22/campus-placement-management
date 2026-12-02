package com.dhaman.campusplacement.job;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 120) String company,
        @NotBlank @Size(max = 120) String location,
        @NotBlank @Size(max = 4000) String description,
        @Size(max = 100) String salaryRange
) {}
