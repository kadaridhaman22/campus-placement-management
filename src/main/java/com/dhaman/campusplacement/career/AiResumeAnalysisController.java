package com.dhaman.campusplacement.career;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/career/profiles")
public class AiResumeAnalysisController {
    private final GeminiResumeAnalysisService geminiResumeAnalysisService;

    public AiResumeAnalysisController(GeminiResumeAnalysisService geminiResumeAnalysisService) {
        this.geminiResumeAnalysisService = geminiResumeAnalysisService;
    }

    @GetMapping("/{candidateId}/analysis/ai")
    public ResumeAnalysisResponse analyseWithAi(@PathVariable Long candidateId) {
        return geminiResumeAnalysisService.analyse(candidateId);
    }
}
