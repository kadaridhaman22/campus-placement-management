package com.dhaman.campusplacement.application;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public record ApplyForJobRequest(@NotNull @Positive Long jobId){}
