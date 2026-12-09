package com.ct666ai.controller;


import com.ct666ai.dto.ChunkRequest;
import com.ct666ai.dto.KnowledgeChunk;
import com.ct666ai.dto.SearchRequest;
import com.ct666ai.dto.SearchResult;
import com.ct666ai.service.KnowledgeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping("/add")
    public void addKnowledge(@RequestBody ChunkRequest chunkRequest)
            throws IllegalAccessException {
        String text=chunkRequest.text();
        int chunkSize=chunkRequest.chunkSize();
        int overlap=chunkRequest.overlap();
        knowledgeService.addDocument(text,chunkSize,overlap);
    }

    @PostMapping("/search")
    public List<SearchResult> searchKnowledge(@RequestBody SearchRequest searchRequest){
        return knowledgeService.search(searchRequest.question(),searchRequest.topK());
    }
}
