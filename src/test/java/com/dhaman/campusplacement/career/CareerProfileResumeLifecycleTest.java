package com.dhaman.campusplacement.career;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CareerProfileResumeLifecycleTest {
    @Test
    void clearingResumeRemovesAllStoredResumeFieldsButKeepsStudentProfile() {
        CareerProfile profile = new CareerProfile(
                42L, "Java, SQL", "Backend engineering", 8.1, 2, 4, 1);
        profile.attachResume("student-resume.pdf", "application/pdf", 2048L,
                "Education\nSkills: Java, SQL\nProjects");

        assertEquals("student-resume.pdf", profile.getResumeFileName());
        assertNotNull(profile.getResumeText());
        assertNotNull(profile.getResumeUploadedAt());

        profile.clearResume();

        assertNull(profile.getResumeFileName());
        assertNull(profile.getResumeContentType());
        assertNull(profile.getResumeSizeBytes());
        assertNull(profile.getResumeText());
        assertNull(profile.getResumeUploadedAt());
        assertEquals(42L, profile.getCandidateId());
        assertEquals("Java, SQL", profile.getSkills());
        assertEquals(8.1, profile.getCgpa());
    }
}