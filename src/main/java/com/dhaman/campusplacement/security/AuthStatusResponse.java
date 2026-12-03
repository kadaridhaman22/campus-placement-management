package com.dhaman.campusplacement.security;
public record AuthStatusResponse(boolean registered,String displayName,String email,String role,String companyName){}
