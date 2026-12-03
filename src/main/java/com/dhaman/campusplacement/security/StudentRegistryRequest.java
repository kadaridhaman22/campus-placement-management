package com.dhaman.campusplacement.security;
import jakarta.validation.constraints.*;
public record StudentRegistryRequest(@NotBlank @Size(max=40) String studentNumber,
 @NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=180) String universityEmail,
 @NotNull @Min(2000) @Max(2100) Integer graduationYear){}
