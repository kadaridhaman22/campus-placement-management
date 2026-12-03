package com.dhaman.campusplacement.career;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "career_profiles", uniqueConstraints = @UniqueConstraint(columnNames = "candidate_id"))
public class CareerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_id", nullable = false, unique = true)
    private Long candidateId;

    @Column(length = 1000)
    private String skills;

    @Column(length = 2000)
    private String careerInterests;

    @Column(nullable = false)
    private Double cgpa = 0.0;

    @Column(nullable = false)
    private Integer projectCount = 0;

    @Column(nullable = false)
    private Integer experienceMonths = 0;

    @Column(nullable = false)
    private Integer certificationCount = 0;

    private String resumeFileName;
    private String resumeContentType;
    private Long resumeSizeBytes;

    // PostgreSQL stores this as TEXT; avoid @Lob's PostgreSQL OID mapping.
    @Column(columnDefinition = "TEXT")
    private String resumeText;

    private LocalDateTime resumeUploadedAt;

    protected CareerProfile() {}

    public CareerProfile(Long candidateId, String skills, String careerInterests, Double cgpa,
                         Integer projectCount, Integer experienceMonths, Integer certificationCount) {
        this.candidateId = candidateId;
        update(skills, careerInterests, cgpa, projectCount, experienceMonths, certificationCount);
    }

    public void update(String skills, String careerInterests, Double cgpa,
                       Integer projectCount, Integer experienceMonths, Integer certificationCount) {
        this.skills = skills;
        this.careerInterests = careerInterests;
        this.cgpa = cgpa;
        this.projectCount = projectCount;
        this.experienceMonths = experienceMonths;
        this.certificationCount = certificationCount;
    }

    public void attachResume(String fileName, String contentType, long sizeBytes, String extractedText) {
        this.resumeFileName = fileName;
        this.resumeContentType = contentType;
        this.resumeSizeBytes = sizeBytes;
        this.resumeText = extractedText;
        this.resumeUploadedAt = LocalDateTime.now();
    }

    public void clearResume() {
        this.resumeFileName = null;
        this.resumeContentType = null;
        this.resumeSizeBytes = null;
        this.resumeText = null;
        this.resumeUploadedAt = null;
    }

    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public String getSkills() { return skills; }
    public String getCareerInterests() { return careerInterests; }
    public Double getCgpa() { return cgpa; }
    public Integer getProjectCount() { return projectCount; }
    public Integer getExperienceMonths() { return experienceMonths; }
    public Integer getCertificationCount() { return certificationCount; }
    public String getResumeFileName() { return resumeFileName; }
    public String getResumeContentType() { return resumeContentType; }
    public Long getResumeSizeBytes() { return resumeSizeBytes; }
    public String getResumeText() { return resumeText; }
    public LocalDateTime getResumeUploadedAt() { return resumeUploadedAt; }
}
