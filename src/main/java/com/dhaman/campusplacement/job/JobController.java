package com.dhaman.campusplacement.job;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {
    private final JobService service;

    public JobController(JobService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<JobResponse> findAll(
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        return service.findAll(activeOnly);
    }

    @GetMapping("/{id}")
    public JobResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/close")
    public JobResponse close(@PathVariable Long id) {
        return service.close(id);
    }
}
