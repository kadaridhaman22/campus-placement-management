package com.dhaman.campusplacement.candidate;

public record CandidateResponse(
        Long id, String fullName, String email, String phone, Integer graduationYear
) {
    public static CandidateResponse from(Candidate candidate) {
        return new CandidateResponse(candidate.getId(), candidate.getFullName(),
                candidate.getEmail(), candidate.getPhone(), candidate.getGraduationYear());
    }
}
