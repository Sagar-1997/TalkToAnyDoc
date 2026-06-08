package com.usecase.backend.service;

import com.usecase.backend.dto.DocumentChunkResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    private static final int CHUNK_SIZE = 1000;
    private static final int CHUNK_OVERLAP = 200;

    public List<DocumentChunkResponse> splitTextIntoChunks(String text) {

        List<DocumentChunkResponse> chunks = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return chunks;
        }

        String cleanText = text
                .replaceAll("\\s+", " ")
                .trim();

        int start = 0;
        int chunkNumber = 1;

        while (start < cleanText.length()) {

            int end = Math.min(start + CHUNK_SIZE, cleanText.length());

            String chunkContent = cleanText.substring(start, end);

            chunks.add(DocumentChunkResponse.builder()
                    .chunkNumber(chunkNumber)
                    .characterCount(chunkContent.length())
                    .content(chunkContent)
                    .build());

            chunkNumber++;

            if (end == cleanText.length()) {
                break;
            }

            start = end - CHUNK_OVERLAP;
        }

        return chunks;
    }
}
