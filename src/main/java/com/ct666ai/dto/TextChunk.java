package com.ct666ai.dto;

public record TextChunk(
        int index,
        int start,
        int end,
        String content
) {

}