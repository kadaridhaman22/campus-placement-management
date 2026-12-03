package com.dhaman.campusplacement.security;
public record StudentRegistryResponse(Long id,String studentNumber,String fullName,String universityEmail,Integer graduationYear,boolean active,boolean claimed){
 public static StudentRegistryResponse from(StudentRegistryEntry e){return new StudentRegistryResponse(e.getId(),e.getStudentNumber(),e.getFullName(),e.getUniversityEmail(),e.getGraduationYear(),e.isActive(),e.getClaimedByFirebaseUid()!=null);}
}
