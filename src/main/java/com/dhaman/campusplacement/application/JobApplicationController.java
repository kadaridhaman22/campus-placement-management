package com.dhaman.campusplacement.application;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
public class JobApplicationController {
    private final JobApplicationService service;

    public JobApplicationController(JobApplicationService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobApplicationResponse apply(@Valid @RequestBody ApplyRequest request) {
        return service.apply(request);
    }

    @GetMapping("/candidate/{candidateId}")
    public List<JobApplicationResponse> findForCandidate(@PathVariable Long candidateId) {
        return service.findForCandidate(candidateId);
    }

    @GetMapping("/job/{jobId}")
    public List<JobApplicationResponse> findForJob(@PathVariable Long jobId) {
        return service.findForJob(jobId);
    }

    @PatchMapping("/{applicationId}/status")
    public JobApplicationResponse updateStatus(@PathVariable Long applicationId,
                                               @Valid @RequestBody StatusUpdateRequest request) {
        return service.updateStatus(applicationId, request.status());
    }
}
