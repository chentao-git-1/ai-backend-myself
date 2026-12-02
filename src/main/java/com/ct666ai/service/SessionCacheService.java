package com.ct666ai.service;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.session.SessionService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class SessionCacheService {

    private final StringRedisTemplate redisTemplate;

    private final SessionService sessionService;

    public SessionCacheService(
            StringRedisTemplate redisTemplate,
            SessionService sessionService) {

        this.redisTemplate = redisTemplate;
        this.sessionService = sessionService;
    }

    public int getMessageCount(String conversationId) {

        String key = "chat:session:count:" + conversationId;

        // TODO 1：从 Redis 中读取缓存
        String message = redisTemplate.opsForValue().get(key);

        int count=0;
        // TODO 2：判断缓存是否存在
        // 如果存在，打印 "Cache Hit"，返回消息数量
        if(message!=null){
            System.out.println("Cache Hit");
            return Integer.parseInt(message);

        }
        // TODO 3：缓存不存在，打印 "Cache Miss"
        // 通过 sessionService 获取全部消息数量
        else{
            System.out.println("Cache Miss");
            List<Message> messages=sessionService.getMessages(conversationId);
            if (message.isEmpty()){
                count=-1;
            }else {
                count = messages.size();
            }
        }

        // TODO 4：将消息数量写入 Redis
        // 设置 5 分钟过期时间
        long min=300+ ThreadLocalRandom.current().nextLong(60);

        redisTemplate.opsForValue().set(key,String.valueOf(count),Duration.ofSeconds(min));

        // TODO 5：返回消息数量
        return count;
    }

    public void evictMessageCount(String conversationId) {

        String key = "chat:session:count:" + conversationId;

        redisTemplate.delete(key);

        // TODO：删除 Redis 中对应的 Key
    }
}