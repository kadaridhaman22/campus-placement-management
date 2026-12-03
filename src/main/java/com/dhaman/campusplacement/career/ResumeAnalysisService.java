package com.dhaman.campusplacement.career;

import com.dhaman.campusplacement.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class ResumeAnalysisService {
    private static final Set<String> SKILLS = Set.of(
            "java", "python", "javascript", "typescript", "c++", "c#", "sql", "spring boot",
            "spring", "hibernate", "react", "angular", "node.js", "html", "css", "git",
            "github", "linux", "docker", "kubernetes", "aws", "azure", "gcp", "rest api",
            "mongodb", "mysql", "postgresql", "machine learning", "data analysis", "pandas",
            "numpy", "tensorflow", "communication", "problem solving", "agile", "testing",
            "selenium", "excel", "power bi"
    );

    private final CareerProfileRepository profileRepository;

    public ResumeAnalysisService(CareerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public ResumeAnalysisResponse analyse(Long candidateId) {
        CareerProfile profile = profileRepository.findByCandidateId(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Career profile", candidateId));
        String text = profile.getResumeText();
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Upload a readable resume before requesting resume analysis.");
        }

        String normalized = text.toLowerCase(Locale.ROOT);
        List<String> skills = SKILLS.stream().filter(skill -> containsPhrase(normalized, skill)).sorted().toList();
        List<String> sections = new ArrayList<>();
        for (String section : List.of("education", "skills", "projects", "experience", "certifications")) {
            if (containsPhrase(normalized, section)) sections.add(section);
        }

        List<String> suggestions = new ArrayList<>();
        if (!sections.contains("education")) suggestions.add("Add a clearly labelled Education section with your qualification and academic results.");
        if (!sections.contains("skills")) suggestions.add("Add a dedicated Skills section with relevant technical and soft skills.");
        if (!sections.contains("projects")) suggestions.add("Describe projects with the problem, technologies used and measurable outcome.");
        if (!sections.contains("experience")) suggestions.add("Include internships, volunteering or practical experience where relevant.");
        if (skills.isEmpty()) suggestions.add("Use standard skill names in your resume so they can be identified more reliably.");
        if (suggestions.isEmpty()) suggestions.add("Your resume contains the main sections detected by this first-pass analyser. Keep every detail accurate and role-relevant.");

        int words = text.trim().split("\\s+").length;
        return new ResumeAnalysisResponse(candidateId, profile.getResumeFileName(), words, skills,
                sections, suggestions, "Text extraction + deterministic skill/section detection",
                "First-pass analysis only. Review every detected item; this is not a generative AI assessment or a hiring decision.");
    }

    private boolean containsPhrase(String text, String phrase) {
        return Pattern.compile("(?i)(?<![a-z0-9])" + Pattern.quote(phrase) + "(?![a-z0-9])")
                .matcher(text).find();
    }
}
