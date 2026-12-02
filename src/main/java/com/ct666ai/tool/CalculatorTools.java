package com.ct666ai.tool;

import org.springframework.stereotype.Component;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;

@Component
public class CalculatorTools {

    @Tool(
            name = "multiply",
            description = "计算两个数字的乘积。当用户需要乘法计算时调用。"
    )
    public String multiply(

            @ToolParam(description = "第一个乘数")
            BigDecimal a,

            @ToolParam(description = "第二个乘数")
            BigDecimal b

    ) {

        // TODO 1：使用 BigDecimal 的 multiply 方法计算乘积
        BigDecimal multiply = a.multiply(b);

        // TODO 2：将结果转换为字符串并返回
        return String.valueOf(multiply);

    }
}