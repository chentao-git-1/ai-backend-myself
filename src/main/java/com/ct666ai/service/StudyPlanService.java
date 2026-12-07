package com.ct666ai.service;


import com.ct666ai.dto.StudyDay;
import com.ct666ai.dto.StudyPlan;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class StudyPlanService {

    private final ChatClient client;



    public StudyPlanService(ChatClient.Builder builder) {

        this.client=builder
                .defaultSystem("你是一名专业的学习规划助手。\n" +
                        "根据用户提供的学习主题生成学习计划。\n" +
                        "\n" +
                        "要求：\n" +
                        "1. 学习计划必须恰好包含3天。\n" +
                        "2. 每天学习时长必须为180分钟。\n" +
                        "3. 每天至少安排3项具体任务。\n" +
                        "4. 任务必须与用户提供的学习主题相关。")
                .build();
    }

    public StudyPlan generatePlan(String message){

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("学习主题不能为空");
        }

        StudyPlan studyPlan=client.prompt()
                .user(message)
                .call()
                .entity(StudyPlan.class);
        if (studyPlan == null) {
            throw new IllegalStateException("AI未能生成有效学习计划");
        }
        validatePlan(studyPlan);
        return studyPlan;

    }

    private void validatePlan(StudyPlan plan) {



        // TODO 1：检查 plan 和 days 是否为空

        if (plan == null || plan.days() == null
                || plan.days().isEmpty()) {
            throw new IllegalStateException("学习计划不能为空");
        }

        List<StudyDay> studyDaysList=plan.days();

        // TODO 2：检查是否恰好有3天
        if(plan.days().size()!=3)
            throw new IllegalStateException("学习计划必须恰好包含三天");

        // TODO 3：遍历每天的学习安排
        for (StudyDay studyDay :studyDaysList){
            System.out.println(studyDay);
            // TODO 4：检查 minutes 是否等于180
            if(studyDay.minutes()!=180)
                throw new IllegalStateException("每天学习时间必须为180分钟");
            if (studyDay.tasks() == null
                    || studyDay.tasks().size() < 3) {
                throw new IllegalStateException("每天至少需要三项任务");
            }

        }







        // TODO 5：检查 tasks 是否至少有3项


    }

}
