package com.ct666ai.controller;

import com.ct666ai.dto.ChunkRequest;
import com.ct666ai.dto.TextChunk;
import com.ct666ai.service.ChunkService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chunks")
public class ChunkController {

    // TODO 1：构造器注入 ChunkService
    private final ChunkService chunkService;

    public ChunkController(ChunkService chunkService) {
        this.chunkService = chunkService;
    }

    @PostMapping
    public List<TextChunk> split(
            @RequestBody ChunkRequest request) throws IllegalAccessException {

        // TODO 2：读取请求参数
        String text=request.text();
        int chunkSize= request.chunkSize();
        int overLap= request.overlap();


        // TODO 3：调用 splitText 并返回结果

        return chunkService.splitText(text, chunkSize, overLap);
    }
}