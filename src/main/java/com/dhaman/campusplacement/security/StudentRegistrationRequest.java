package com.dhaman.campusplacement.security;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record StudentRegistrationRequest(@NotBlank @Size(max=40) String studentNumber){}
