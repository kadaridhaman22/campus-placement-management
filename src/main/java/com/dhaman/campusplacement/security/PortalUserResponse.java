package com.dhaman.campusplacement.security;
public record PortalUserResponse(Long id,String displayName,String email,String role,String companyName,boolean active){
 public static PortalUserResponse from(PortalUser u){return new PortalUserResponse(u.getId(),u.getDisplayName(),u.getEmail(),u.getRole().name(),u.getCompanyName(),u.isActive());}
}
