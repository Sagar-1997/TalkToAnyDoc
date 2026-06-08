package com.usecase.backend.controller;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.usecase.backend.dto.DocumentUploadResponse;
import com.usecase.backend.service.DocumentService;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentUploadResponse uploadDocument(@RequestParam("file") MultipartFile file) {
        return documentService.uploadDocument(file);
    }

    @GetMapping("/upload-config")
    public Map<String, Object> getUploadConfig() {
        return Map.of(
                "maxFileSizeMb", 100,
                "allowedTypes", List.of(".pdf", ".docx"));
    }
}
