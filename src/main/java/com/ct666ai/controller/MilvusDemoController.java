package com.ct666ai.controller;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

//@RestController
//@RequestMapping("/api/milvus-demo")
public class MilvusDemoController {

    private final VectorStore vectorStore;

    public MilvusDemoController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // 写入两段实验文本
    @PostMapping("/seed")
    public Map<String, Object> seed() {

        List<Document> documents = List.of(
                new Document(
                        "本项目的知识库支持上传 TXT、Markdown 和 PDF 文件，"
                                + "上传后会先提取文本，再进行分块。",
                        Map.of("source", "上传说明")
                ),
                new Document(
                        "每个聊天会话使用独立的 conversationId，"
                                + "不同会话通过各自的会话编号区分。",
                        Map.of("source", "会话说明")
                )
        );

        vectorStore.add(documents);

        return Map.of("inserted", documents.size());
    }

    // 根据问题检索相似文本
    @GetMapping("/search")
    public List<Document> search(
            @RequestParam("question") String question) {

        if (question.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "问题不能为空"
            );
        }

        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(2)
                .similarityThreshold(0.0)
                .build();

        return vectorStore.similaritySearch(request);
    }
}