package com.dhaman.campusplacement.career;

import com.dhaman.campusplacement.job.Job;
import com.dhaman.campusplacement.job.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobRecommendationServiceTest {
    @Mock private CareerProfileRepository profileRepository;
    @Mock private JobRepository jobRepository;

    @Test
    void ranksRolesByDetectedSkillOverlapAndExplainsGaps() {
        CareerProfile profile = new CareerProfile(7L, "Java, SQL", "Backend development",
                8.0, 2, 0, 0);
        Job job = new Job("Graduate Backend Developer", "Example Co", "Hyderabad",
                "Build services with Java, Spring Boot, SQL and Docker.", "4-6 LPA");
        when(profileRepository.findByCandidateId(7L)).thenReturn(Optional.of(profile));
        when(jobRepository.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of(job));

        List<JobRecommendationResponse> results =
                new JobRecommendationService(profileRepository, jobRepository).recommend(7L);

        assertEquals(1, results.size());
        assertEquals(50.0, results.get(0).matchScore());
        assertTrue(results.get(0).matchedSkills().containsAll(List.of("java", "sql")));
        assertTrue(results.get(0).skillsToExplore().containsAll(List.of("spring boot", "docker")));
        assertTrue(results.get(0).explanation().contains("Matched 2 of 4"));
    }

    @Test
    void doesNotConfuseJavaWithJavaScript() {
        CareerProfile profile = new CareerProfile(8L, "Java", "Frontend", 8.0, 1, 0, 0);
        Job job = new Job("Frontend Developer", "Example Co", "Remote",
                "Build interfaces with JavaScript and React.", "3-5 LPA");
        when(profileRepository.findByCandidateId(8L)).thenReturn(Optional.of(profile));
        when(jobRepository.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of(job));

        List<JobRecommendationResponse> results =
                new JobRecommendationService(profileRepository, jobRepository).recommend(8L);

        assertEquals(0.0, results.get(0).matchScore());
        assertTrue(results.get(0).matchedSkills().isEmpty());
    }
    @Test
    void careerInterestsAloneDoNotCountAsDemonstratedSkills() {
        CareerProfile profile = new CareerProfile(9L, "", "I am interested in Java development",
                8.0, 0, 0, 0);
        Job job = new Job("Java Developer", "Example Co", "Remote",
                "Build backend services using Java.", "3-5 LPA");
        when(profileRepository.findByCandidateId(9L)).thenReturn(Optional.of(profile));
        when(jobRepository.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of(job));

        List<JobRecommendationResponse> results =
                new JobRecommendationService(profileRepository, jobRepository).recommend(9L);

        assertEquals(0.0, results.get(0).matchScore());
        assertTrue(results.get(0).matchedSkills().isEmpty());
    }

}

