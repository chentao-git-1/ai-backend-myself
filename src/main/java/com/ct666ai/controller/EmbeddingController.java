package com.ct666ai.controller;

import com.ct666ai.service.EmbeddingDemoService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/embedding")
public class EmbeddingController {

    private final EmbeddingDemoService embeddingDemoService;

    public EmbeddingController(
            EmbeddingDemoService embeddingDemoService) {
        this.embeddingDemoService = embeddingDemoService;
    }

    @PostMapping
    public Map<String, Object> generate(
            @RequestBody Map<String, String> request) throws IllegalAccessException {

        // TODO 1：获取 text
        String text=request.get("text");

        // TODO 2：调用 EmbeddingDemoService
        return embeddingDemoService.generateEmbedding(text);

    }

    @PostMapping("/similarity")
    public Map<String, Object> similarity(
            @RequestBody Map<String, String> request) throws IllegalAccessException {

        // TODO 1：获取 text1 和 text2
        String text1=request.get("text1");
        String text2=request.get("text2");

        // TODO 2：调用 calculateSimilarity()
        double cos = embeddingDemoService.calculateSimilarity(text1, text2);

        // TODO 3：返回两个文本和相似度
        return Map.of(
                "text1", text1,
                "text2", text2,
                "similarity", cos
        );
    }
}