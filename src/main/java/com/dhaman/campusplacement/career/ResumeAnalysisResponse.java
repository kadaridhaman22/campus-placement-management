package com.dhaman.campusplacement.career;

import java.util.List;

public record ResumeAnalysisResponse(
        Long candidateId,
        String resumeFileName,
        int extractedWordCount,
        List<String> detectedSkills,
        List<String> detectedSections,
        List<String> improvementSuggestions,
        String analysisMethod,
        String note
) {}
