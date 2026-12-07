package com.ct666ai.dto;

import java.util.List;

public record StudyDay(
        int day,
        String topic,
        int minutes,
        List<String> tasks
) {}