package com.ct666ai.service;


import com.ct666ai.dto.StudyPlan;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class StudyPlanService {

    private final ChatClient client;



    public StudyPlanService(ChatClient.Builder builder, SessionCacheService sessionCacheService, SessionService sessionService, ChatModel chatModel) {



        this.client=builder
                .defaultSystem("你是一名学习计划教师，专门给学生定制学习计划")
                .build();
    }

    public StudyPlan generatePlan(String message){
        return client.prompt()
                .user(message)
                .call()
                .entity(StudyPlan.class);

    }

}
