package com.dhaman.campusplacement.candidate;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {
    private final CandidateService service;

    public CandidateController(CandidateService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidateResponse create(@Valid @RequestBody CandidateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CandidateResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public CandidateResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CandidateResponse update(@PathVariable Long id,
                                    @Valid @RequestBody CandidateRequest request) {
        return service.update(id, request);
    }
}
