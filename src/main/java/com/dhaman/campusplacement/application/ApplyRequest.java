package com.dhaman.campusplacement.application;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ApplyRequest(
        @NotNull @Positive Long candidateId,
        @NotNull @Positive Long jobId
) {}
