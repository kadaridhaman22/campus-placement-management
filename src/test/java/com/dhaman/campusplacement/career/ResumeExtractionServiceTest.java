package com.dhaman.campusplacement.career;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class ResumeExtractionServiceTest {
    private final ResumeExtractionService service = new ResumeExtractionService();

    @Test
    void rejectsUnsupportedFileExtensions() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "portfolio.png", "image/png", new byte[]{1, 2, 3});

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.extract(file));

        assertTrue(error.getMessage().contains("Unsupported file extension"));
    }

    @Test
    void rejectsFilesLargerThanFiveMegabytes() {
        byte[] content = new byte[(int) ResumeExtractionService.MAX_FILE_SIZE + 1];
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", content);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.extract(file));

        assertTrue(error.getMessage().contains("5 MB"));
    }

    @Test
    void rejectsFakePdfContentEvenWhenExtensionLooksValid() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", "this is not a PDF document".getBytes());

        assertThrows(IllegalArgumentException.class, () -> service.extract(file));
    }
}
