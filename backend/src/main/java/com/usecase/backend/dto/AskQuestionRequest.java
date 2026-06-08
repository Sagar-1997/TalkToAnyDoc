package com.usecase.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AskQuestionRequest {

    @NotNull(message = "Document id is required")
    private Long documentId;

    @NotBlank(message = "Question is required")
    private String question;
}