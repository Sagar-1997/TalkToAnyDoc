package com.usecase.backend.service;

import com.usecase.backend.exception.InvalidFileException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class TextExtractionService {

    public String extractText(MultipartFile file) {
        String fileName = file.getOriginalFilename();

        try {
            if (fileName != null && fileName.toLowerCase().endsWith(".pdf")) {
                return extractFromPdf(file);
            }

            if (fileName != null && fileName.toLowerCase().endsWith(".docx")) {
                return extractFromDocx(file);
            }

            throw new InvalidFileException("Upload only valid file format");

        } catch (IOException ex) {
            throw new InvalidFileException("Unable to read document content");
        }
    }

    private String extractFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractFromDocx(MultipartFile file) throws IOException {
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            StringBuilder text = new StringBuilder();

            document.getParagraphs().forEach(paragraph -> text.append(paragraph.getText()).append("\n"));

            return text.toString();
        }
    }
}