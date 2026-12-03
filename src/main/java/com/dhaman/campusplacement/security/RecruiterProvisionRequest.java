package com.dhaman.campusplacement.security;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record RecruiterProvisionRequest(@NotBlank @Size(max=128) String firebaseUid,
 @NotBlank @Email @Size(max=180) String email,@NotBlank @Size(max=120) String displayName,
 @NotBlank @Size(max=160) String companyName){}
