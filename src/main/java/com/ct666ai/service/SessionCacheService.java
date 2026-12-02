package com.ct666ai.service;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.session.SessionService;
import org.springframework.dao.DataAccessException;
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
        String message=null;

        // 1：从 Redis 中读取缓存
        try {
            message = redisTemplate.opsForValue().get(key);
        }catch (DataAccessException e){
            System.out.println(e);
            System.out.println("redis报错");
            List<Message> messages=sessionService.getMessages(conversationId);
            return messages.size();

        }

        int count=0;
        // 2：判断缓存是否存在
        // 如果存在，打印 "Cache Hit"，返回消息数量
        if(message!=null){
            System.out.println("Cache Hit");
            return Integer.parseInt(message);

        }
        // 3：缓存不存在，打印 "Cache Miss"
        // 通过 sessionService 获取全部消息数量
        else{
            System.out.println("Cache Miss");
            List<Message> messages=sessionService.getMessages(conversationId);
            if (messages.isEmpty()){
                count=-1;
            }else {
                count = messages.size();
            }
        }

        // 4：将消息数量写入 Redis
        // 设置 5 分钟过期时间
        long min=300+ ThreadLocalRandom.current().nextLong(60);

        try {
            redisTemplate.opsForValue().set(key
                    , String.valueOf(count)
                    , count == -1 ? Duration.ofSeconds(30) : Duration.ofSeconds(min));
        }catch (DataAccessException e){
            System.out.println(e);

        }

        // 5：返回消息数量
        return count;
    }

    public void evictMessageCount(String conversationId) {

        String key = "chat:session:count:" + conversationId;

        // 删除 Redis 中对应的 Key
        try {
            redisTemplate.delete(key);
        }catch (DataAccessException e){
            System.out.println(e);
            System.out.println("删除缓存失败");
        }


    }
}