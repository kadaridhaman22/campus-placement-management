package com.dhaman.campusplacement.career;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/career/profiles")
public class ResumeAnalysisController {
    private final ResumeAnalysisService analysisService;

    public ResumeAnalysisController(ResumeAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/{candidateId}/analysis")
    public ResumeAnalysisResponse analyse(@PathVariable Long candidateId) {
        return analysisService.analyse(candidateId);
    }
}
