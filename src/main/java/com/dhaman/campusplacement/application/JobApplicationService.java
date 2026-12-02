package com.dhaman.campusplacement.application;

import com.dhaman.campusplacement.candidate.Candidate;
import com.dhaman.campusplacement.candidate.CandidateRepository;
import com.dhaman.campusplacement.common.DuplicateResourceException;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import com.dhaman.campusplacement.job.Job;
import com.dhaman.campusplacement.job.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class JobApplicationService {
    private final JobApplicationRepository applications;
    private final CandidateRepository candidates;
    private final JobRepository jobs;

    public JobApplicationService(JobApplicationRepository applications,
                                 CandidateRepository candidates,
                                 JobRepository jobs) {
        this.applications = applications;
        this.candidates = candidates;
        this.jobs = jobs;
    }

    public JobApplicationResponse apply(ApplyRequest request) {
        Candidate candidate = candidates.findById(request.candidateId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", request.candidateId()));
        Job job = jobs.findById(request.jobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", request.jobId()));

        if (!job.isActive()) {
            throw new IllegalStateException("This job is no longer accepting applications");
        }
        if (applications.existsByCandidate_IdAndJob_Id(candidate.getId(), job.getId())) {
            throw new DuplicateResourceException("This candidate has already applied for this job");
        }

        return JobApplicationResponse.from(applications.save(new JobApplication(candidate, job)));
    }

    @Transactional(readOnly = true)
    public List<JobApplicationResponse> findForCandidate(Long candidateId) {
        if (!candidates.existsById(candidateId)) {
            throw new ResourceNotFoundException("Candidate", candidateId);
        }
        return applications.findByCandidate_IdOrderByAppliedAtDesc(candidateId)
                .stream().map(JobApplicationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<JobApplicationResponse> findForJob(Long jobId) {
        if (!jobs.existsById(jobId)) throw new ResourceNotFoundException("Job", jobId);
        return applications.findByJob_IdOrderByAppliedAtDesc(jobId)
                .stream().map(JobApplicationResponse::from).toList();
    }

    public JobApplicationResponse updateStatus(Long applicationId, ApplicationStatus nextStatus) {
        JobApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

        ApplicationStatus current = application.getStatus();
        if (!isAllowedTransition(current, nextStatus)) {
            throw new IllegalStateException("Cannot change application status from "
                    + current + " to " + nextStatus);
        }

        application.setStatus(nextStatus);
        return JobApplicationResponse.from(applications.save(application));
    }

    private boolean isAllowedTransition(ApplicationStatus current, ApplicationStatus next) {
        if (current == next) return true;
        return switch (current) {
            case APPLIED -> next == ApplicationStatus.UNDER_REVIEW
                    || next == ApplicationStatus.REJECTED || next == ApplicationStatus.WITHDRAWN;
            case UNDER_REVIEW -> next == ApplicationStatus.SHORTLISTED
                    || next == ApplicationStatus.REJECTED;
            case SHORTLISTED -> next == ApplicationStatus.HIRED
                    || next == ApplicationStatus.REJECTED;
            case HIRED, REJECTED, WITHDRAWN -> false;
        };
    }
}
