package com.dhaman.campusplacement.application;

import com.dhaman.campusplacement.candidate.Candidate;
import com.dhaman.campusplacement.job.Job;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_candidate_job_application",
           columnNames = {"candidate_id", "job_id"}))
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.APPLIED;

    @Column(nullable = false)
    private LocalDateTime appliedAt;

    protected JobApplication() {}

    public JobApplication(Candidate candidate, Job job) {
        this.candidate = candidate;
        this.job = job;
        this.status = ApplicationStatus.APPLIED;
    }

    @PrePersist
    void onCreate() {
        if (appliedAt == null) appliedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Candidate getCandidate() { return candidate; }
    public Job getJob() { return job; }
    public ApplicationStatus getStatus() { return status; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
}
