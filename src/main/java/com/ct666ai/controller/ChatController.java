package com.ct666ai.controller;

import com.ct666ai.dto.RagChatRequest;
import com.ct666ai.service.ChatService;
import com.ct666ai.service.SessionCacheService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api")

public class ChatController {


    private final ChatService chatService;
    private final SessionCacheService sessionCacheService;


    public ChatController(ChatService chatService, SessionCacheService sessionCacheService) {
        this.chatService = chatService;
        this.sessionCacheService = sessionCacheService;
    }

    @PostMapping("/chat")
    public Map<String, String> chat(
            @RequestBody Map<String, String> request) {

        String message = request.get("message");
        String conversationId = request.get("conversationId");

        String answer = chatService.chat(message, conversationId);

        return Map.of(
                "role", "assistant",
                "content", answer
        );
    }
    @PostMapping(
            value = "/chat/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> streamChat(@RequestBody Map<String,String> request){
        // TODO：使用 Spring AI 实现流式模型调用
        // TODO 1：获取用户输入
        String message = request.get("message");

        String conversation=request.get("conversationId");
        // TODO 2：调用 ChatService 的流式方法
        Flux<String> stringFlux = chatService.streamChat(message,conversation);
        // TODO 3：返回 Flux
        return stringFlux;

    }

    @GetMapping("/session/count")
    public int getMessageCount(
            @RequestParam String conversationId) {

        // TODO：调用 SessionCacheService
        return sessionCacheService.getMessageCount(conversationId);
    }

    @PostMapping(
            value = "/chat/rag/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> ragChat(
            @RequestBody RagChatRequest request) {

        // TODO：调用 ChatService 的 streamRagChat()
        return chatService.streamRagChat(
                request.documentId(),
                request.question(),
                request.conversationId(),
                request.topK());
    }



}
