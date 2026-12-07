package com.ct666ai.service;

import com.ct666ai.tool.CalculatorTools;
import com.ct666ai.tool.SessionTools;
import com.ct666ai.tool.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;

@Service
public class ChatService {

    private final ChatClient client;

    private final SessionService sessionService;

    private final SessionCacheService sessionCacheService;

    private final CalculatorTools calculatorTools;

    private final TimeTools timeTools;

    private final SessionTools sessionTools;

    public ChatService(ChatClient.Builder builder, ChatModel chatModel, SessionService sessionService, SessionCacheService sessionCacheService, CalculatorTools calculatorTools, TimeTools timeTools, SessionTools sessionTools){
        this.sessionService = sessionService;
        this.sessionCacheService = sessionCacheService;
        this.calculatorTools = calculatorTools;
        this.timeTools = timeTools;
        this.sessionTools = sessionTools;

//        sessionService=DefaultSessionService.builder()
//                .sessionRepository(
//                        InMemorySessionRepository.builder().build()
//                )
//                .build();

        ChatModelSummarizer summarizer =
                ChatModelSummarizer.builder(chatModel)
                        //1：使用 .systemPrompt(...) 添加你自己的摘要要求
                        .systemPrompt("你是一位摘要提炼师，你的任务就是去提炼摘要，使用中文保留项目名称、代号、技术选型等关键事实。\n" +
                                "结合已有摘要和新提供的对话进行整理，不编造信息。\n" +
                                "只输出摘要，不继续回答聊天记录中的问题。")
                        .build();
        this.client=builder
                .defaultSystem("ai")
                .defaultAdvisors(
                        SessionAdvisors.builder(this.sessionService)
                                .compaction(
                                        //上下文管理窗口超过两轮触发（）
                                        new TurnCountTrigger(2),
                                        WindowCompactionStrategy.builder()
                                                //觉得留下多少
                                                .lastTurns(2)
                                                //2：调用 .summarizer(...)，传入上面创建的摘要器
                                                .summarizer(summarizer)
                                                .build()
                                ).build()
                )

                .build();


    }



    public String chat(
            String message,String conversationId){
        try {
            return client.prompt()
                    .user(message)
                    .advisors(SessionAdvisors.session(conversationId))
                    .tools(calculatorTools,timeTools,sessionTools)
                    .toolContext(Map.of("conversationId", conversationId))
                    .call()
                    .content();
        }finally {
            sessionCacheService.evictMessageCount(conversationId);
        }
    }

    public Flux<String> streamChat(String message,String conversationId){
        return client.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(conversationId))
                .tools(calculatorTools,timeTools,sessionTools)
                .toolContext(Map.of("conversationId", conversationId))
                .stream()
                .content()
                .doFinally(signalType -> {
                    sessionCacheService.evictMessageCount(conversationId);
                })
                .doOnComplete(() -> {
                    System.out.println(
                            "active="
                                    + sessionService
                                    .getActiveMessages(conversationId)
                                    .size()
                                    + ", all="
                                    + sessionService
                                    .getMessages(conversationId)
                                    .size()
                    );

                    sessionService.getActiveMessages(conversationId)
                            .forEach(msg -> System.out.println(
                                    msg.getMessageType() + ": " + msg.getText()
                            ));
                });
    }


}
