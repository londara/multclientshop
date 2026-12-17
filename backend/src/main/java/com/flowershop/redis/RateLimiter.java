package com.flowershop.redis;

import org.slf4j.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.*;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.List;

/** Counts requests. All Spring Boot servers share the same count. */
@Component
public class RateLimiter {
    private static final Logger log = LoggerFactory.getLogger(RateLimiter.class);

    // Adds 1 and sets the end time in one step
    private static final RedisScript<Long> COUNT = new DefaultRedisScript<>("""
            local n = redis.call('INCR', KEYS[1])
            if n == 1 then redis.call('PEXPIRE', KEYS[1], ARGV[1]) end
            return n
            """, Long.class);

    private final StringRedisTemplate redis;

    RateLimiter(StringRedisTemplate redis) { this.redis = redis; }

    public boolean allow(String name, int max, Duration time) {
        try {
            Long count = redis.execute(COUNT, List.of("limit:" + name), String.valueOf(time.toMillis()));
            return count == null || count <= max;
        } catch (RuntimeException e) {
            log.warn("Redis is not available, the limit is off: {}", e.getMessage());
            return true;
        }
    }
}
