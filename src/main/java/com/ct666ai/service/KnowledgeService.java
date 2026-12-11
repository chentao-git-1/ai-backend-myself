package com.ct666ai.service;

import com.ct666ai.dto.KnowledgeChunk;
import com.ct666ai.dto.SearchRequest;
import com.ct666ai.dto.SearchResult;
import com.ct666ai.dto.TextChunk;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class KnowledgeService {

    private final ChunkService chunkService;

    private final VectorStore vectorStore;

    private final List<KnowledgeChunk> store =
            new CopyOnWriteArrayList<>();
    // TODO：通过构造器完成三个依赖的注入
    public KnowledgeService(ChunkService chunkService, VectorStore vectorStore) {
        this.chunkService = chunkService;

        this.vectorStore = vectorStore;
    }


    public Map<String, Object> addDocument(
            String text,
            int chunkSize,
            int overlap) throws IllegalAccessException {

        // 一个原始文档，只生成一个 documentId
        String documentId = UUID.randomUUID().toString();

        List<TextChunk> chunks =
                chunkService.splitText(text, chunkSize, overlap);

        List<Document> documents = new ArrayList<>();

        for (TextChunk chunk : chunks) {

            // TODO 1：创建 metadata
            // 包含 documentId、chunkIndex、start、end
            Map<String, Object> metadata=new HashMap<>();
            metadata.put("documentId",documentId);
            metadata.put("chunkIndex",chunk.index());
            metadata.put("start",chunk.start());
            metadata.put("end",chunk.end());

            // TODO 2：用 chunk.content() 和 metadata
            // 创建一个新的 Spring AI Document
            Document document=new Document(chunk.content(),metadata);

            // TODO 3：把这个 Document 加入 documents
            documents.add(document);
        }

        // TODO 4：调用 vectorStore，一次提交 documents
        vectorStore.add(documents);

        // TODO 5：返回原来的响应结构
        // documentId：原始文档ID
        // TextChunkSize：片段数量
        return Map.of(
                "documentId",documentId,
                "TextChunkSize",documents.size()
        );

    }

    public List<SearchResult> search(
            String question,
            int topK) {

        if (question == null || question.isBlank() || topK <= 0) {
            throw new IllegalArgumentException("查询参数不合法");
        }

//        SearchRequest request = SearchRequest.builder()
//                .query(question)
//                .topK(topK)
//                .similarityThreshold(0.0)
//                .build();
        SearchRequest request =new SearchRequest(question,topK);

                List<Document> documents =
                vectorStore.similaritySearch(String.valueOf(request));

        List<SearchResult> results = new ArrayList<>();

        for (Document document : documents) {

            Map<String, Object> metadata = document.getMetadata();

            // TODO 1：取出原始 documentId
            String documentId=document.getId();

            // TODO 2：取出 chunkIndex、start、end
            int index =
                    ((Number) metadata.get("chunkIndex")).intValue();
            int start =((Number) document.getMetadata().get("start")).intValue();
            int end =((Number) document.getMetadata().get("end")).intValue();

            // TODO 3：用这些信息和 document.getText()
            // 重新创建 TextChunk
            TextChunk textChunk=new TextChunk(index,start,end,document.getText());

            // TODO 4：用 documentId、TextChunk、document.getScore()
            // 创建 SearchResult，并加入 results
            SearchResult searchResult=new SearchResult(documentId, textChunk,document.getScore());
            results.add(searchResult);
        }

        return results;
    }



}