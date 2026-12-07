package com.ct666ai.tool;

import com.ethlo.time.DateTime;
import org.springframework.stereotype.Component;
import org.springframework.ai.tool.annotation.Tool;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class TimeTools {

    @Tool(
            name = "getCurrentTime",
            description = "获取当前服务器的日期和时间。"
    )
    public String getCurrentTime() {

        // TODO 1：获取当前时间
        ZonedDateTime  nowTime=ZonedDateTime .now();

        // TODO 2：格式化为 yyyy-MM-dd HH:mm:ss z
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

        // TODO 3：返回时间字符串
        return dateTimeFormatter.format(nowTime);

    }
}