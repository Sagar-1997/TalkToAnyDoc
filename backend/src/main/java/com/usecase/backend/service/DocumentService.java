package com.usecase.backend.service;

import com.usecase.backend.dto.DocumentChunkResponse;
import com.usecase.backend.dto.DocumentUploadResponse;
import com.usecase.backend.entity.Document;
import com.usecase.backend.entity.DocumentChunk;
import com.usecase.backend.exception.InvalidFileException;
import com.usecase.backend.repository.DocumentChunkRepository;
import com.usecase.backend.repository.DocumentRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private static final long MAX_FILE_SIZE = 100L * 1024 * 1024;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

    private final TextExtractionService textExtractionService;
    private final TextChunkingService textChunkingService;
    private final DocumentRepository documentRepository;
    private final DocumentEmbeddingService documentEmbeddingService;
    private final DocumentChunkRepository documentChunkRepository;

    @Transactional
    public DocumentUploadResponse uploadDocument(MultipartFile file) {

        validateFile(file);

        String extractedText = textExtractionService.extractText(file);

        if (extractedText == null || extractedText.isBlank()) {
            throw new InvalidFileException("No readable text found in document");
        }

        List<DocumentChunkResponse> chunkResponses = textChunkingService.splitTextIntoChunks(extractedText);

        Document document = Document.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .fileSize(file.getSize())
                .totalCharacters(extractedText.length())
                .totalChunks(chunkResponses.size())
                .build();

        List<DocumentChunk> chunkEntities = chunkResponses.stream()
                .map(chunk -> DocumentChunk.builder()
                        .chunkNumber(chunk.getChunkNumber())
                        .content(chunk.getContent())
                        .characterCount(chunk.getCharacterCount())
                        .document(document)
                        .build())
                .toList();

        document.setChunks(chunkEntities);

        Document savedDocument = documentRepository.save(document);
        for (DocumentChunk chunk : savedDocument.getChunks()) {

            float[] embedding = documentEmbeddingService.generateEmbedding(chunk.getContent());

            String embeddingString = documentEmbeddingService.toPgVectorString(embedding);

            documentChunkRepository.updateEmbedding(
                    chunk.getId(),
                    embeddingString);
        }

        return DocumentUploadResponse.builder()
                .documentId(savedDocument.getId())
                .fileName(savedDocument.getFileName())
                .message("Document uploaded successfully")
                .build();
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File is required");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException("File size should not be more than 100MB");
        }

        String contentType = file.getContentType();

        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new InvalidFileException("Upload only valid file format");
        }
    }
}