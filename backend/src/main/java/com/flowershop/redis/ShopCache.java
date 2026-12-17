package com.flowershop.redis;

import org.slf4j.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import java.time.Duration;
import java.util.function.Supplier;

/** Keeps public shop data in Redis for a short time, so PostgreSQL has less work. */
@Component
public class ShopCache {
    private static final Logger log = LoggerFactory.getLogger(ShopCache.class);
    private static final String VERSION = "shop:version";
    private static final Duration LIFE = Duration.ofSeconds(60);

    private final StringRedisTemplate redis;
    private final JsonMapper json;

    ShopCache(StringRedisTemplate redis, JsonMapper json) {
        this.redis = redis;
        this.json = json;
    }

    /** Returns the saved answer, or loads it from PostgreSQL and saves it. */
    public <T> T get(String name, TypeReference<T> type, Supplier<T> loadFromDatabase) {
        String key = null;
        try {
            key = "shop:" + redis.opsForValue().get(VERSION) + ":" + name;
            String saved = redis.opsForValue().get(key);
            if (saved != null) return json.readValue(saved, type);
        } catch (RuntimeException e) {
            log.warn("Redis read failed, using PostgreSQL: {}", e.getMessage());
            key = null;
        }
        T data = loadFromDatabase.get();
        if (key != null) {
            try {
                redis.opsForValue().set(key, json.writeValueAsString(data), LIFE);
            } catch (RuntimeException e) {
                log.warn("Redis write failed: {}", e.getMessage());
            }
        }
        return data;
    }

    /** Call this in every admin change. New requests then use a new version of the keys. */
    public void clear() {
        afterCommit(() -> redis.opsForValue().increment(VERSION));
    }

    /** Waits until PostgreSQL has saved the change. A Redis problem never breaks the request. */
    static void afterCommit(Runnable work) {
        Runnable safe = () -> {
            try {
                work.run();
            } catch (RuntimeException e) {
                log.warn("Redis update failed: {}", e.getMessage());
            }
        };
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            safe.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { safe.run(); }
        });
    }
}
