package com.dhaman.campusplacement.career;

import java.util.List;

public record ReadinessScoreResponse(
        Long candidateId,
        double totalScore,
        int maximumScore,
        Breakdown breakdown,
        List<String> recommendations,
        String interpretation
) {
    public record Breakdown(double skills, double academics, double projects,
                            double experience, double resume, double certifications) {}
}
