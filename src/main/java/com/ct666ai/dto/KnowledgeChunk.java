package com.ct666ai.dto;

public record KnowledgeChunk(
        String documentId,
        TextChunk chunk,
        float[] vector
) {}