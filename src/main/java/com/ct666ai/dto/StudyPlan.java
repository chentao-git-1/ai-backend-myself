package com.ct666ai.dto;

import java.util.List;

public record StudyPlan(
        String title,
        List<StudyDay> days
) {}