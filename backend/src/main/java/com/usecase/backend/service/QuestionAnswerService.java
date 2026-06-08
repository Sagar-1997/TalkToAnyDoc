package com.usecase.backend.service;

import com.usecase.backend.dto.AskQuestionRequest;
import com.usecase.backend.dto.AskQuestionResponse;
import com.usecase.backend.entity.DocumentChunk;
import com.usecase.backend.repository.DocumentChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionAnswerService {

    private static final int TOP_K = 5;

    private final DocumentChunkRepository documentChunkRepository;
    private final AiQuestionAnswerService aiQuestionAnswerService;
    private final DocumentEmbeddingService documentEmbeddingService;

    public AskQuestionResponse askQuestion(AskQuestionRequest request) {

        float[] questionEmbedding = documentEmbeddingService.generateEmbedding(request.getQuestion());

        String questionEmbeddingString = documentEmbeddingService.toPgVectorString(questionEmbedding);

        List<DocumentChunk> relevantChunks = documentChunkRepository.findRelevantChunksByEmbedding(
                request.getDocumentId(),
                questionEmbeddingString,
                TOP_K);

        String context = relevantChunks.stream()
                .map(DocumentChunk::getContent)
                .reduce("", (a, b) -> a + "\n\n" + b);

        String answer = aiQuestionAnswerService.generateAnswer(
                context,
                request.getQuestion());

        return AskQuestionResponse.builder()
                .question(request.getQuestion())
                .answer(answer)
                .build();
    }
}