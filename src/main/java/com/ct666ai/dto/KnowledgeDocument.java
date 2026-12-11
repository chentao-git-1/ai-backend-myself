package com.ct666ai.dto;

public record KnowledgeDocument(
        String documentId,
        String filename,
        int chunkCount
) {}