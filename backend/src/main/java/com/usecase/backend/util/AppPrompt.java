package com.usecase.backend.util;

public class AppPrompt {

    public static String generateAiQuestionAnswerPrompt(String context, String question) {
        return """
                You are an AI assistant.

                Answer ONLY from the provided document context.

                If the answer is not present, say exactly:
                "I could not find this information in the uploaded document."

                Format rules:
                1. Do not start with phrases like "Based on the provided document context", "According to the document", or "From the given context".
                2. Start directly with the answer.
                3. Use numbered points whenever possible.
                4. Put each point on a separate line.
                5. Keep answers clear and readable.

                Document Context:
                %s

                User Question:
                %s
                """
                .formatted(context, question);
    }

    public static String summaryPrompt(String context) {
        return """
                Summarize the uploaded document using only the provided content.

                Return the summary as bullet points.

                Put each point on a separate line.

                Example:

                1. Point one

                2. Point two

                3. Point three

                Document Content:
                %s
                """.formatted(context);
    }
}
