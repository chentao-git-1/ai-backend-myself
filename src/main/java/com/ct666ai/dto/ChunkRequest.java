package com.ct666ai.dto;

public record ChunkRequest(
        String text,
        int chunkSize,
        int overlap
) {}