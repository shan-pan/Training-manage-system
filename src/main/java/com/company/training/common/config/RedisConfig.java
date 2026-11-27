package com.company.training.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * Redis 配置类
 */
@Configuration
public class RedisConfig {

    /**
     * SETBIT 原子判定 + 置位，并刷新 TTL；返回旧值（1 = 今天已经签过）。
     * KEYS[1] = bitmap key, ARGV[1] = bit offset, ARGV[2] = ttl seconds
     */
    @Bean
    public DefaultRedisScript<Long> checkinScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setResultType(Long.class);
        script.setScriptText("""
                local old = redis.call('SETBIT', KEYS[1], ARGV[1], 1)
                redis.call('EXPIRE', KEYS[1], ARGV[2])
                return old
                """);
        return script;
    }
}
