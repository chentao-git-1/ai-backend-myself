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
}