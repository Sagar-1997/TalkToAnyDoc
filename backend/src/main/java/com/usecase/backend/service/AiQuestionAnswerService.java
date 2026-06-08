package com.usecase.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.usecase.backend.util.AppPrompt;

@Service
@RequiredArgsConstructor
public class AiQuestionAnswerService {

    private final ChatClient.Builder chatClientBuilder;

    public String generateAnswer(String context, String question) {

        ChatClient chatClient = chatClientBuilder.build();

        String prompt = AppPrompt.generateAiQuestionAnswerPrompt(context, question);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
