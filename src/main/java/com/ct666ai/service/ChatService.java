package com.ct666ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatService {

    private final ChatClient client;

    public ChatService(ChatClient.Builder builder){
        this.client=builder
                .defaultSystem("你是一名Java后端开发老师。\n" +
                        "任务：帮助学生掌握Java后端开发。\n" +
                        "背景：学生具备Spring Boot基础。\n" +
                        "约束：先讲原理，不直接提供练习答案。\n" +
                        "输出要求：原理讲解、代码示例、思考题。")
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .compaction(
                                        //上下文管理窗口超过两轮触发（）
                                        new TurnCountTrigger(2),
                                        WindowCompactionStrategy.builder()
                                                //觉得留下多少
                                                .lastTurns(2)
                                                .build()
                                ).build()
                )
                .build();
    }

    SessionService sessionService =
            DefaultSessionService.builder()
                    .sessionRepository(
                            InMemorySessionRepository.builder().build()
                    )
                    .build();

    public String chat(
            String message,String conversationId){
        return client.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> streamChat(String message,String conversationId){
        return client.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content()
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
