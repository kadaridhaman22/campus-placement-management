package com.dhaman.campusplacement.career;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadinessScoringServiceTest {
    private final ReadinessScoringService service = new ReadinessScoringService();

    @Test
    void completeProfileCanReachOneHundredWithAllRubricEvidence() {
        String resume = ("Education Skills Projects Experience Certifications ").repeat(30);
        CareerProfile profile = new CareerProfile(1L,
                "Java, Python, SQL, Spring, HTML, CSS, JavaScript, Git, Linux, Testing",
                "Backend engineering", 10.0, 4, 12, 4);
        profile.attachResume("resume.pdf", "application/pdf", 2048, resume);

        ReadinessScoreResponse result = service.calculate(profile);

        assertEquals(100.0, result.totalScore());
        assertEquals(100, result.maximumScore());
        assertEquals(25.0, result.breakdown().skills());
        assertEquals(20.0, result.breakdown().academics());
        assertEquals(20.0, result.breakdown().projects());
        assertEquals(15.0, result.breakdown().experience());
        assertEquals(10.0, result.breakdown().resume());
        assertEquals(10.0, result.breakdown().certifications());
    }

    @Test
    void missingResumeDoesNotInventResumeQualityPoints() {
        CareerProfile profile = new CareerProfile(2L, "Java, SQL", "Backend", 8.0, 2, 3, 1);

        ReadinessScoreResponse result = service.calculate(profile);

        assertEquals(0.0, result.breakdown().resume());
        assertTrue(result.totalScore() < 100.0);
        assertFalse(result.recommendations().isEmpty());
    }

    @Test
    void scoreNeverExceedsOneHundred() {
        CareerProfile profile = new CareerProfile(3L,
                "Java, Python, SQL, Spring, HTML, CSS, JavaScript, Git, Linux, Testing, Docker",
                "Software engineering", 10.0, 100, 600, 100);
        profile.attachResume("resume.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                1024, ("Education Skills Projects Experience ").repeat(40));

        assertEquals(100.0, service.calculate(profile).totalScore());
    }
    @Test
    void skillCountIsCaseInsensitive() {
        CareerProfile profile = new CareerProfile(4L, "Java, java, SQL", "Backend", 7.0, 0, 0, 0);

        ReadinessScoreResponse result = service.calculate(profile);

        assertEquals(5.0, result.breakdown().skills());
    }

}

