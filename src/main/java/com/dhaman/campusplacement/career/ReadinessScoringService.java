package com.dhaman.campusplacement.career;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class ReadinessScoringService {

    public ReadinessScoreResponse calculate(CareerProfile profile) {
        double skills = Math.min(10, tokens(profile.getSkills()).size()) * 2.5;
        double academics = profile.getCgpa() * 2.0;
        double projects = Math.min(profile.getProjectCount(), 4) * 5.0;
        double experience = Math.min(profile.getExperienceMonths(), 12) * 1.25;
        double resume = resumeScore(profile.getResumeText());
        double certifications = Math.min(profile.getCertificationCount(), 4) * 2.5;
        double total = round(skills + academics + projects + experience + resume + certifications);

        List<String> recommendations = new ArrayList<>();
        if (skills < 25) recommendations.add("Add and demonstrate more relevant technical and soft skills.");
        if (academics < 14) recommendations.add("Add complete academic information and highlight strong subject results.");
        if (projects < 20) recommendations.add("Build up to four substantial projects and describe your individual contribution.");
        if (experience < 15) recommendations.add("Add internships, volunteering, freelance work or practical experience where available.");
        if (resume < 8) recommendations.add("Improve resume completeness with clear education, skills, projects and experience sections.");
        if (certifications < 10) recommendations.add("Add relevant, verifiable certifications that support your target roles.");
        if (recommendations.isEmpty()) recommendations.add("Strong profile coverage. Keep your projects and skills aligned with the roles you want.");

        String interpretation = total >= 80 ? "Strong profile coverage"
                : total >= 60 ? "Good foundation with room to improve"
                : total >= 40 ? "Developing profile"
                : "Early-stage profile — start by completing the missing sections";

        return new ReadinessScoreResponse(profile.getCandidateId(), total, 100,
                new ReadinessScoreResponse.Breakdown(round(skills), round(academics),
                        round(projects), round(experience), round(resume), round(certifications)),
                recommendations, interpretation);
    }

    private double resumeScore(String text) {
        if (text == null || text.isBlank()) return 0;
        String normalized = text.toLowerCase(Locale.ROOT);
        int words = text.trim().split("\\s+").length;
        double score = words >= 150 ? 4.0 : words >= 60 ? 2.0 : 1.0;
        for (String section : List.of("education", "skills", "projects", "experience")) {
            if (normalized.contains(section)) score += 1.5;
        }
        return Math.min(10, score);
    }

    private List<String> tokens(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split("[,;\\n]"))
                .map(String::trim).map(s -> s.toLowerCase(Locale.ROOT))\n                .filter(s -> !s.isBlank()).distinct().toList();
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
