package com.ct666ai.dto;

public record RagChatRequest(
        String question,
        String conversationId,
        int topK
) {}