package com.dhaman.campusplacement.job;

import com.dhaman.campusplacement.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class JobService {
    private final JobRepository jobs;

    public JobService(JobRepository jobs) { this.jobs = jobs; }

    public JobResponse create(JobRequest request) {
        Job job = new Job(request.title(), request.company(), request.location(),
                request.description(), request.salaryRange());
        return JobResponse.from(jobs.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> findAll(boolean activeOnly) {
        List<Job> result = activeOnly ? jobs.findByActiveTrueOrderByCreatedAtDesc()
                : jobs.findAll();
        return result.stream().map(JobResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public JobResponse findById(Long id) {
        return JobResponse.from(getJob(id));
    }

    public JobResponse update(Long id, JobRequest request) {
        Job job = getJob(id);
        job.update(request.title(), request.company(), request.location(),
                request.description(), request.salaryRange());
        return JobResponse.from(jobs.save(job));
    }

    public JobResponse close(Long id) {
        Job job = getJob(id);
        job.close();
        return JobResponse.from(jobs.save(job));
    }

    private Job getJob(Long id) {
        return jobs.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Job", id));
    }
}
