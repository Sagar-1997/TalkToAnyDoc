package com.usecase.backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AskQuestionResponse {

    private String question;

    private String answer;

}