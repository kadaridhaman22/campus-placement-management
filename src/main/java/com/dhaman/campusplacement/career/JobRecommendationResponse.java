package com.dhaman.campusplacement.career;

import java.util.List;

public record JobRecommendationResponse(
        Long candidateId,
        Long jobId,
        String jobTitle,
        String company,
        String location,
        double matchScore,
        List<String> matchedSkills,
        List<String> skillsToExplore,
        String explanation
) {}
