package com.ct666ai.dto;

public record SearchRequest(
        String question,
        int topK,
        String documentId
) {}