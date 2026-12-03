package com.dhaman.campusplacement.config;

import com.dhaman.campusplacement.job.JobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "app.demo-data.enabled=true")
class DemoDataConfigurationTest {

    @Autowired
    private JobRepository jobs;

    @Test
    void loadsOnlyClearlyLabelledFictionalOpportunitiesIntoAnEmptyDatabase() {
        assertEquals(3, jobs.count());
        assertTrue(jobs.findAll().stream()
                .allMatch(job -> job.getDescription().startsWith("DEMO OPPORTUNITY — not a real vacancy.")));
    }
}
