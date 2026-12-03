package com.dhaman.campusplacement.career;

import com.dhaman.campusplacement.job.Job;
import com.dhaman.campusplacement.job.JobRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DemoJobDataInitializer implements ApplicationRunner {
    private final JobRepository jobRepository;

    public DemoJobDataInitializer(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (jobRepository.count() > 0) return;

        List<Job> sampleJobs = List.of(
                new Job("Graduate Java Backend Developer", "Northstar Technologies", "Hyderabad",
                        "Graduate role building REST APIs with Java, Spring Boot, SQL, Git, testing and Docker. Strong problem solving and communication are valued.",
                        "₹4–7 LPA"),
                new Job("Junior Frontend Developer", "PixelCraft Labs", "Bengaluru",
                        "Build responsive interfaces using HTML, CSS, JavaScript, TypeScript and React. Work with REST APIs, Git and agile teams.",
                        "₹3.5–6 LPA"),
                new Job("Associate Data Analyst", "InsightBridge", "Hyderabad",
                        "Analyse business datasets using SQL, Python, Excel, pandas and data visualisation. Communication and analytical problem solving are important.",
                        "₹3–5.5 LPA"),
                new Job("QA Automation Engineer - Trainee", "QualityWorks", "Pune",
                        "Create automated tests for web applications. Skills include Java, Python, Selenium, testing, REST APIs, SQL and Git.",
                        "₹3–5 LPA"),
                new Job("Cloud Support Associate", "Nimbus Cloud Services", "Remote - India",
                        "Support cloud infrastructure and deployments. Familiarity with AWS, Linux, networking, Docker, scripting, troubleshooting and communication is useful.",
                        "₹3.5–6 LPA")
        );
        jobRepository.saveAll(sampleJobs);
    }
}
