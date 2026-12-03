package com.dhaman.campusplacement.career;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GeminiResumeAnalysisServiceTest {

    @Test
    void usesDeterministicAnalysisWhenGeminiKeyIsNotConfigured() {
        CareerProfileRepository repository = mock(CareerProfileRepository.class);
        ResumeAnalysisService deterministic = mock(ResumeAnalysisService.class);
        CareerProfile profile = new CareerProfile(42L, "Java, SQL", "Backend", 8.0, 2, 0, 1);
        profile.attachResume("resume.pdf", "application/pdf", 123L, "Education Java SQL Projects");
        when(repository.findByCandidateId(42L)).thenReturn(Optional.of(profile));

        ResumeAnalysisResponse expected = new ResumeAnalysisResponse(
                42L, "resume.pdf", 4, List.of("java", "sql"),
                List.of("education", "projects"), List.of("Add measurable project outcomes."),
                "Deterministic rules", "First-pass analysis.");
        when(deterministic.analyse(42L)).thenReturn(expected);

        GeminiResumeAnalysisService service = new GeminiResumeAnalysisService(
                repository, deterministic, new ObjectMapper());
        ReflectionTestUtils.setField(service, "apiKey", "");

        ResumeAnalysisResponse actual = service.analyse(42L);

        assertEquals("Deterministic fallback", actual.analysisMethod());
        assertTrue(actual.note().contains("Gemini is not configured"));
        assertEquals(expected.detectedSkills(), actual.detectedSkills());
        verify(deterministic).analyse(42L);
    }

    @Test
    void rejectsAiAnalysisWhenNoResumeHasBeenUploaded() {
        CareerProfileRepository repository = mock(CareerProfileRepository.class);
        ResumeAnalysisService deterministic = mock(ResumeAnalysisService.class);
        CareerProfile profile = new CareerProfile(42L, "Java", "Backend", 8.0, 1, 0, 0);
        when(repository.findByCandidateId(42L)).thenReturn(Optional.of(profile));

        GeminiResumeAnalysisService service = new GeminiResumeAnalysisService(
                repository, deterministic, new ObjectMapper());

        assertThrows(IllegalStateException.class, () -> service.analyse(42L));
        verifyNoInteractions(deterministic);
    }
}
