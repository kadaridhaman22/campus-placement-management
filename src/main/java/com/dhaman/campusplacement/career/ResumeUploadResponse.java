package com.dhaman.campusplacement.career;

import java.time.LocalDateTime;
import java.util.List;

public record ResumeUploadResponse(
        Long candidateId,
        String fileName,
        String contentType,
        long sizeBytes,
        int extractedWordCount,
        List<String> detectedSections,
        LocalDateTime uploadedAt,
        String message
) {}
