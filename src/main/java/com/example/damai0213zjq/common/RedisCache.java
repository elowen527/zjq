package com.example.damai0213zjq.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存工具。所有操作失败时自动降级，不影响数据库主流程。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisCache {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public <T> T get(String key, TypeReference<T> typeReference) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            return json == null ? null : objectMapper.readValue(json, typeReference);
        } catch (Exception e) {
            log.warn("Redis 读取失败，降级查询数据库，key={}", key, e);
            return null;
        }
    }

    public void set(String key, Object value, long seconds) {
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value), seconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis 写入失败，key={}", key, e);
        }
    }

    public String getString(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis 读取失败，key={}", key, e);
            return null;
        }
    }

    public void setString(String key, String value, long seconds) {
        try {
            redisTemplate.opsForValue().set(key, value, seconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis 写入失败，key={}", key, e);
        }
    }

    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.warn("Redis 判断 key 失败，key={}", key, e);
            return false;
        }
    }

    public void deleteByPrefix(String prefix) {
        try {
            Set<String> keys = redisTemplate.keys(prefix + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("Redis 清理缓存失败，prefix={}", prefix, e);
        }
    }
}
