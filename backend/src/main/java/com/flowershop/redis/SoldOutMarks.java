package com.flowershop.redis;

import org.slf4j.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.*;

/** Remembers which sizes are sold out, so checkout can refuse them without a transaction. */
@Component
public class SoldOutMarks {
    private static final Logger log = LoggerFactory.getLogger(SoldOutMarks.class);
    private static final Duration LIFE = Duration.ofSeconds(30);   // a wrong mark ends by itself

    private final StringRedisTemplate redis;

    SoldOutMarks(StringRedisTemplate redis) { this.redis = redis; }

    public boolean anySoldOut(Collection<Long> variantIds) {
        try {
            var marks = redis.opsForValue().multiGet(variantIds.stream().map(SoldOutMarks::key).toList());
            return marks != null && marks.stream().anyMatch(Objects::nonNull);
        } catch (RuntimeException e) {
            log.warn("Redis is not available, PostgreSQL will check the stock: {}", e.getMessage());
            return false;
        }
    }

    public void mark(long variantId) {
        try {
            redis.opsForValue().set(key(variantId), "1", LIFE);
        } catch (RuntimeException e) {
            log.warn("Redis write failed: {}", e.getMessage());
        }
    }

    /** Call this when stock comes back: cancelled order, restock or correction. */
    public void remove(long variantId) {
        ShopCache.afterCommit(() -> redis.delete(key(variantId)));
    }

    private static String key(long variantId) { return "soldout:" + variantId; }
}
