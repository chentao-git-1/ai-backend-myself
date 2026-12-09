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
                "vector", vector
        );
    }

    public double cosineSimilarity(
            float[] vector1,
            float[] vector2) {



        // TODO 3：检查两个向量的维度是否相同
        int dimensions1=vector1.length;
        int dimensions2=vector2.length;
        if (dimensions1!=dimensions2){
            throw new IllegalStateException("向量的维度出错");
        }

        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        // TODO 4：使用 for 循环计算点积和两个向量的模长平方
        for(int i=0;i<dimensions1;i++){
            dotProduct+=vector1[i]*vector2[i];
            norm1+=vector1[i]*vector1[i];
            norm2+=vector2[i]*vector2[i];

        }

        // TODO 5：检查模长是否为0
        if(norm1==0||norm2==0){
            throw new IllegalStateException ("模长错误");
        }


        // TODO 6：计算并返回余弦相似度
        return dotProduct/Math.sqrt(norm1)/Math.sqrt(norm2);

    }

    public double calculateSimilarity(
            Object text1,
            String text2){

        float[] vector1;
        if (text1 instanceof String)
            vector1 =embeddingModel.embed(text1.toString());
        else
            vector1= (float[]) text1;
        float[] vector2=embeddingModel.embed(text2);

        return cosineSimilarity(vector1, vector2);

    }
}