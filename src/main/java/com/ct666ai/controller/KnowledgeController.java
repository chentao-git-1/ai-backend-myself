package com.ct666ai.controller;


import com.ct666ai.dto.ChunkRequest;
import com.ct666ai.dto.KnowledgeDocument;
import com.ct666ai.dto.SearchRequest;
import com.ct666ai.dto.SearchResult;
import com.ct666ai.service.DocumentParserService;
import com.ct666ai.service.KnowledgeService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    private final DocumentParserService documentParserService;

    public KnowledgeController(KnowledgeService knowledgeService, DocumentParserService documentParserService) {
        this.knowledgeService = knowledgeService;
        this.documentParserService = documentParserService;
    }

    @PostMapping("/add")
    public Map<String, Object> addKnowledge(
            @RequestBody ChunkRequest request) throws IllegalAccessException {

        return knowledgeService.addDocument(
                request.text(),
                request.chunkSize(),
                request.overlap()
        );
    }

    @PostMapping("/search")
    public List<SearchResult> searchKnowledge(@RequestBody SearchRequest searchRequest){
        return knowledgeService.search(
                searchRequest.question()
                ,searchRequest.topK()
                ,searchRequest.documentId());
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, Object> upload(
            @RequestParam("file") MultipartFile file)
            throws IOException, IllegalAccessException {

        // TODO 1：调用 DocumentParserService 提取文本
        String extractText = documentParserService.extractText(file);
        // TODO 2：调用已有的 KnowledgeService.addDocument()
        return knowledgeService.addUploadedDocument(
                extractText,
                file.getOriginalFilename(),
                file.getSize()
        );

        // TODO 3：返回入库结果

    }

    @GetMapping("/documents")
    public List<KnowledgeDocument> listDocuments() {

        // TODO：调用 Service 查询文档列表
        return knowledgeService.listDocuments();

    }
}
