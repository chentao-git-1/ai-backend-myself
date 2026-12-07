package com.ct666ai.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;

@Service
public class EmbeddingDemoService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingDemoService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public Map<String, Object> generateEmbedding(String text) throws IllegalAccessException {

        // TODO 1：检查 text 是否为空
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("文本不能为空");
        }


        // TODO 2：调用 embeddingModel.embed(text)

        float[] vector = embeddingModel.embed(text);

        // TODO 3：获取向量维度
        int dimensions=vector.length;


        // TODO 4：截取前10个向量数字
        float[] vectorPreview = Arrays.copyOf(vector, Math.min(10, vector.length));

        return Map.of(
                "text", text,
                "dimensions", dimensions,
                "vectorPreview", vectorPreview
        );
    }
}