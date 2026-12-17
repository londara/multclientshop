package com.flowershop;

import com.flowershop.redis.ShopCache;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Runs only when TEST_REDIS_PORT is set. It uses Redis database 15, so other data is not touched. */
@EnabledIfEnvironmentVariable(named = "TEST_REDIS_PORT", matches = "\\d+")
class RedisTest extends ApiTest {
    @Autowired StringRedisTemplate redis;
    @Autowired ShopCache cache;

    @DynamicPropertySource
    static void redisOn(DynamicPropertyRegistry r) {
        r.add("spring.data.redis.port", () -> System.getenv("TEST_REDIS_PORT"));
        r.add("spring.data.redis.database", () -> "15");
    }

    @BeforeEach
    @AfterEach
    void clean() {
        for (String pattern : List.of("soldout:*", "limit:*", "shop:*")) redis.delete(redis.keys(pattern));
    }

    @Test
    void shopDataIsCachedUntilAnAdminChange() throws Exception {
        getUrl("/api/store/products/1").andExpect(jsonPath("$.name").value("Monstera"));
        getUrl("/api/store/products").andExpect(jsonPath("$.items[0].name").value("Monstera"));
        getUrl("/api/store/shop").andExpect(status().isOk());
        getUrl("/api/store/categories").andExpect(jsonPath("$[0].name").value("Indoor"));
        db.update("update products set name = 'New name'");
        getUrl("/api/store/products/1").andExpect(jsonPath("$.name").value("Monstera"));
        getUrl("/api/store/products").andExpect(jsonPath("$.items[0].name").value("Monstera"));
        send(HttpMethod.PATCH, "/api/admin/products/1/visibility", Map.of("visible", true));
        getUrl("/api/store/products/1").andExpect(jsonPath("$.name").value("New name"));
        getUrl("/api/store/products").andExpect(jsonPath("$.items[0].name").value("New name"));
    }

    @Test
    void soldOutSizesAreMarked() throws Exception {
        UUID key = UUID.randomUUID();
        order(key, 1, 1, 2700).andExpect(status().isCreated());
        order(UUID.randomUUID(), 1, 1, 2700).andExpect(status().isConflict());
        assertTrue(redis.hasKey("soldout:1"));
        order(UUID.randomUUID(), 1, 1, 2700).andExpect(jsonPath("$.detail").value("មានទំនិញមួយអស់ស្តុកហើយ"));
        order(key, 1, 1, 2700).andExpect(status().isCreated());        // the buyer still gets their order
        send(HttpMethod.POST, "/api/admin/variants/1/stock", Map.of("changeQty", 1, "reason", "restock"));
        assertFalse(redis.hasKey("soldout:1"));
    }

    @Test
    void loginAttemptsAreLimited() throws Exception {
        for (int i = 1; i <= 12; i++) {
            mvc.perform(post("/api/admin/login").header("X-Forwarded-For", "false-" + i + ", 5.5.5.5")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"email\":\"a@example.com\",\"password\":\"no\"}"))
                    .andExpect(status().is(i <= 10 ? 401 : 429));
        }
    }
}
