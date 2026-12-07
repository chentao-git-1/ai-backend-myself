package com.ct666ai.controller;

import com.ct666ai.dto.StudyPlan;
import com.ct666ai.service.StudyPlanService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/study-plan")
public class StudyPlanController {

    // TODO 1：注入 StudyPlanService
    private final StudyPlanService studyPlanService;

    public StudyPlanController(StudyPlanService studyPlanService) {
        this.studyPlanService = studyPlanService;
    }

    @PostMapping
    public StudyPlan generate(
            @RequestBody Map<String, String> request) {

        // TODO 2：获取 topic
        String topic = request.get("topic");


        // TODO 3：调用 Service 并返回结果
        StudyPlan studyPlan = studyPlanService.generatePlan(topic);

        return studyPlan;
    }
}