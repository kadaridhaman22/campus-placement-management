package com.dhaman.campusplacement.career;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/career/recommendations")
public class JobRecommendationController {
    private final JobRecommendationService recommendationService;

    public JobRecommendationController(JobRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/{candidateId}")
    public List<JobRecommendationResponse> recommend(@PathVariable Long candidateId) {
        return recommendationService.recommend(candidateId);
    }
}
