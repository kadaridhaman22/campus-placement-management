package com.dhaman.campusplacement.career;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CareerProfileRequest(
        @Size(max = 1000) String skills,
        @Size(max = 2000) String careerInterests,
        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,
        @NotNull @Min(0) @Max(100) Integer projectCount,
        @NotNull @Min(0) @Max(600) Integer experienceMonths,
        @NotNull @Min(0) @Max(100) Integer certificationCount
) {}
