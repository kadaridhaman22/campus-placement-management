package com.dhaman.campusplacement.career;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@Service
public class ResumeExtractionService {
    public static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> SUPPORTED_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/msword"
    );

    private final Tika tika = new Tika();

    public ExtractedResume extract(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a non-empty resume file.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Resume must be 5 MB or smaller.");
        }

        String fileName = file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename();
        String extension = fileName.toLowerCase(Locale.ROOT);
        if (!(extension.endsWith(".pdf") || extension.endsWith(".docx") || extension.endsWith(".doc"))) {
            throw new IllegalArgumentException("Unsupported file extension. Upload PDF, DOCX or DOC.");
        }

        try (var detectionStream = file.getInputStream();
             var parsingStream = file.getInputStream()) {
            String detectedType = tika.detect(detectionStream, fileName);
            if (!SUPPORTED_TYPES.contains(detectedType)) {
                throw new IllegalArgumentException("The uploaded file content is not a supported PDF or Word document.");
            }
            String text = tika.parseToString(parsingStream);
            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException("No readable text was found. Scanned PDFs may need OCR before they can be analysed.");
            }
            String safeName = fileName.replaceAll("[\\\\/\\r\\n]", "_");
            return new ExtractedResume(safeName, detectedType, file.getSize(), text.trim());
        } catch (IOException ex) {
            throw new IllegalArgumentException("The resume could not be read. Check that the file is a valid PDF or Word document.", ex);
        } catch (org.apache.tika.exception.TikaException ex) {
            throw new IllegalArgumentException("The resume could not be parsed. Check that the document is not damaged or encrypted.", ex);
        }
    }

    public record ExtractedResume(String fileName, String contentType, long sizeBytes, String text) {}
}
