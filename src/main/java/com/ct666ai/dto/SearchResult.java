package com.ct666ai.dto;

public record SearchResult(
        String documentId,
        TextChunk chunk,
        double score
) {}