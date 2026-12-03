package com.dhaman.campusplacement.career;

import com.dhaman.campusplacement.common.ResourceNotFoundException;
import com.dhaman.campusplacement.job.Job;
import com.dhaman.campusplacement.job.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;\nimport java.util.regex.Pattern;

@Service
public class JobRecommendationService {
    private static final Set<String> SKILL_CATALOGUE = Set.of(
            "java", "python", "javascript", "typescript", "c", "c++", "c#", "sql",
            "spring", "spring boot", "hibernate", "react", "angular", "node.js",
            "html", "css", "git", "github", "linux", "docker", "kubernetes",
            "aws", "azure", "gcp", "rest", "api", "mongodb", "mysql", "postgresql",
            "machine learning", "data analysis", "pandas", "numpy", "tensorflow",
            "communication", "problem solving", "agile", "testing", "junit"
    );

    private final CareerProfileRepository profileRepository;
    private final JobRepository jobRepository;

    public JobRecommendationService(CareerProfileRepository profileRepository, JobRepository jobRepository) {
        this.profileRepository = profileRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional(readOnly = true)
    public List<JobRecommendationResponse> recommend(Long candidateId) {
        CareerProfile profile = profileRepository.findByCandidateId(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Career profile", candidateId));
        Set<String> studentSkills = splitSkills(profile.getSkills());
        String studentEvidence = (profile.getCareerInterests() == null ? "" : profile.getCareerInterests())
                + " " + (profile.getResumeText() == null ? "" : profile.getResumeText());
        return jobRepository.findByActiveTrueOrderByCreatedAtDesc().stream()
                .map(job -> score(candidateId, job, studentSkills, studentEvidence))
                .sorted((a, b) -> Double.compare(b.matchScore(), a.matchScore()))
                .toList();
    }

    private JobRecommendationResponse score(Long candidateId, Job job, Set<String> studentSkills, String evidence) {
        String jobText = (job.getTitle() + " " + job.getDescription()).toLowerCase(Locale.ROOT);
        Set<String> required = SKILL_CATALOGUE.stream()
                .filter(skill -> containsPhrase(jobText, skill))
                .collect(LinkedHashSet::new, Set::add, Set::addAll);

        if (required.isEmpty()) {
            required = splitSkills(job.getTitle());
        }

        Set<String> matched = new LinkedHashSet<>();
        Set<String> missing = new LinkedHashSet<>();
        for (String requirement : required) {
            if (studentSkills.contains(requirement) || containsPhrase(evidence, requirement)) {
                matched.add(requirement);
            } else {
                missing.add(requirement);
            }
        }

        double score = required.isEmpty() ? 0.0 : Math.round((matched.size() * 1000.0 / required.size())) / 10.0;
        String explanation = required.isEmpty()
                ? "This listing needs clearer skill requirements before a reliable match can be calculated."
                : matched.isEmpty()
                    ? "No listed skills currently match the requirements detected in this job description."
                    : "Matched " + matched.size() + " of " + required.size() + " detected job skills. Review the gaps before applying.";

        return new JobRecommendationResponse(candidateId, job.getId(), job.getTitle(), job.getCompany(),
                job.getLocation(), score, List.copyOf(matched), List.copyOf(missing), explanation);
    }

    private boolean containsPhrase(String text, String phrase) {\n        if (text == null || text.isBlank()) return false;\n        return Pattern.compile("(?i)(?<![a-z0-9])" + Pattern.quote(phrase) + "(?![a-z0-9])")\n                .matcher(text).find();\n    }\n\n    private Set<String> splitSkills(String value) {
        if (value == null || value.isBlank()) return Set.of();
        return Arrays.stream(value.toLowerCase(Locale.ROOT).split("[,;\\n]"))
                .map(String::trim).filter(s -> !s.isBlank())
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }
}
