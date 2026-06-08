package com.usecase.backend.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.usecase.backend.dto.AskQuestionRequest;
import com.usecase.backend.dto.AskQuestionResponse;
import com.usecase.backend.service.QuestionAnswerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionAnswerService questionAnswerService;

    @PostMapping
    public AskQuestionResponse askQuestion(
            @Valid @RequestBody AskQuestionRequest request) {

        return questionAnswerService.askQuestion(request);
    }

}