package com.ct666ai.service;

import com.ct666ai.dto.KnowledgeChunk;
import com.ct666ai.dto.SearchResult;
import com.ct666ai.dto.TextChunk;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class KnowledgeService {

    private final ChunkService chunkService;

    private final EmbeddingModel embeddingModel;

    private final EmbeddingDemoService embeddingDemoService;

    private final List<KnowledgeChunk> store =
            new CopyOnWriteArrayList<>();
    // TODO：通过构造器完成三个依赖的注入
    public KnowledgeService(ChunkService chunkService, EmbeddingModel embeddingModel, EmbeddingDemoService embeddingDemoService) {
        this.chunkService = chunkService;
        this.embeddingModel = embeddingModel;
        this.embeddingDemoService = embeddingDemoService;
    }


    public Map<String, Object> addDocument(
            String text,
            int chunkSize,
            int overlap) throws IllegalAccessException {

        // TODO 1：生成唯一的 documentId
        String  documentId= UUID.randomUUID().toString();

        // TODO 2：调用 ChunkService 进行文本分块
        List<TextChunk> textChunks = chunkService.splitText(text, chunkSize, overlap);

        List<KnowledgeChunk> knowledgeChunks=new ArrayList<>();

        // TODO 3：遍历所有 TextChunk
        for(TextChunk textChunk:textChunks){
            // TODO 4：将每个片段转换成向量
            float[] vector = embeddingModel.embed(textChunk.content());

            // TODO 5：创建 KnowledgeChunk 对象
            KnowledgeChunk knowledgeChunk=new KnowledgeChunk(documentId,textChunk, vector);
            // TODO 6：将生成成功的片段加入 store

            knowledgeChunks.add(knowledgeChunk);

        }
        store.addAll(knowledgeChunks);






        // TODO 7：返回文档ID和片段数量
        return Map.of(
                "documentId",documentId,
                "TextChunkSize",textChunks.size()
        );
    }

    public List<SearchResult> search(
            String question,
            int topK) {

        // TODO 1：校验 question 和 topK

        if (question == null || question.isBlank() || topK <= 0) {
            throw new IllegalArgumentException("查询参数不合法");
        }
        // TODO 2：如果知识库为空，返回空集合
        if (store.isEmpty())
            return List.of();


        // TODO 3：生成用户问题的向量
        float[] embed = embeddingModel.embed(question);

        List<SearchResult> results = new ArrayList<>();

        // TODO 4：遍历 store
        for(KnowledgeChunk s:store){
            // TODO 5：计算问题向量与每个文档向量的相似度
            double calculateSimilarity = embeddingDemoService
                    .cosineSimilarity(embed, s.vector());
            // TODO 6：创建 SearchResult 并加入 results
            SearchResult searchResult=new SearchResult(s.documentId(),s.chunk(),calculateSimilarity);
            results.add(searchResult);
        }

        // TODO 7：按照 score 从大到小排序
        results.sort(
                Comparator.comparingDouble(SearchResult::score)
                        .reversed()
        );


        // TODO 8：返回前 topK 个结果
         return results.subList(0,Math.min(topK, results.size()));

    }



}