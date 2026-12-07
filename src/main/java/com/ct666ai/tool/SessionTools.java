package com.ct666ai.tool;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SessionTools {

    private final SessionService sessionService;

    public SessionTools(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Tool(
            name = "getSessionMessageCount",
            description = "查询当前会话保存的全部消息数量或活动上下文消息数量"
    )
    public String getSessionMessageCount(

            @ToolParam(description = "查询范围：all表示全部消息，active表示活动上下文消息")
            String scope,

            ToolContext toolContext
    ) {

        // TODO 1：从 ToolContext 获取 conversationId
        Object value = toolContext.getContext().get("conversationId");

        // TODO 2：检查 conversationId 是否为空
        if (!(value instanceof String conversationId)
                || conversationId.isBlank()) {
            return "无效会话上下文";
        }

        List<Message> messages=new ArrayList<>();

        if("all".equals(scope))

            messages = sessionService.getMessages(conversationId);

        else if("active".equals(scope))
            messages=sessionService.getActiveMessages(conversationId);
        else
            return "错误";


        int count=messages.size();

        return String.valueOf(count);

        // TODO 3：根据 scope 查询对应的消息数量

        // TODO 4：返回查询结果，非法 scope 返回错误提示

    }
}