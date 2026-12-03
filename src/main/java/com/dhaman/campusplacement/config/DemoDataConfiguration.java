package com.dhaman.campusplacement.config;

import com.dhaman.campusplacement.job.Job;
import com.dhaman.campusplacement.job.JobRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Loads clearly fictional sample vacancies for local demonstrations.
 * Disable with app.demo-data.enabled=false outside local/demo environments.
 */
@Configuration
public class DemoDataConfiguration {

    @Bean
    @ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
    ApplicationRunner loadDemoPlacements(JobRepository jobs) {
        return args -> {
            if (jobs.count() > 0) {
                return;
            }

            jobs.save(new Job(
                    "Junior Java Developer",
                    "Demo Technology Solutions",
                    "Hyderabad",
                    "DEMO OPPORTUNITY — not a real vacancy. Entry-level Java role covering Core Java, OOP, SQL, REST APIs and Spring Boot. Intended for demonstrating the student placement workflow.",
                    "Illustrative: 3–5 LPA"
            ));

            jobs.save(new Job(
                    "Graduate Software Engineer",
                    "Demo Digital Systems",
                    "Bengaluru",
                    "DEMO OPPORTUNITY — not a real vacancy. Graduate role covering programming fundamentals, problem solving, Git, databases and software testing. Intended for demonstrating the student placement workflow.",
                    "Illustrative: 4–6 LPA"
            ));

            jobs.save(new Job(
                    "IT Support Associate",
                    "Demo Enterprise Services",
                    "Hyderabad",
                    "DEMO OPPORTUNITY — not a real vacancy. Entry-level IT support role covering operating systems, networking fundamentals, troubleshooting and customer communication. Intended for demonstrating the student placement workflow.",
                    "Illustrative: 2.5–3.5 LPA"
            ));
        };
    }
}
