package com.ct666ai.dto;

public record RagChatRequest(
        String documentId,
        String question,
        String conversationId,
        int topK
) {}