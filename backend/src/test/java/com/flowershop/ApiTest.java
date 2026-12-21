package com.flowershop;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/**
 * Starts the real application with its own temporary PostgreSQL, so your own database is never touched.
 * Redis is off here, which also proves that the shop works without it.
 */
@SpringBootTest(properties = {"spring.data.redis.port=1", "API_DOCS=false"})
@TestPropertySource("classpath:test.env.properties")
@AutoConfigureMockMvc
abstract class ApiTest {
    static final String EMAIL = "admin@example.com";
    static final String PASSWORD = "correct-horse-1";
    static final Path UPLOADS = Path.of("target/test-uploads").toAbsolutePath();
    private static final EmbeddedPostgres POSTGRES = startPostgres();

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired JsonMapper json;
    Cookie admin;

    @DynamicPropertySource
    static void settings(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
        r.add("spring.datasource.username", () -> "postgres");
        r.add("spring.datasource.password", () -> "postgres");
        r.add("app.upload-dir", UPLOADS::toString);
        r.add("app.admin.email", () -> EMAIL);
        r.add("app.admin.password", () -> PASSWORD);
        r.add("app.admin.reset-password", () -> "");
        r.add("app.jwt.secret", () -> Base64.getEncoder().encodeToString(new byte[32]));
    }

    /** Category 1, product 1 with size 1 (S, $25.00, 1 left) and size 2 (L, $30.00, 5 left), delivery time 1. */
    @BeforeEach
    void prepareShop() throws Exception {
        db.execute("truncate categories, customers, delivery_slots restart identity cascade");
        db.update("""
                update shop_settings set delivery_fee_cents = 200, free_delivery_on = true,
                       free_delivery_min_cents = 3000, logo_path = null""");
        db.update("insert into categories (name) values ('Indoor')");
        db.update("insert into products (category_id, name, shop_name, is_visible) values (1, 'Monstera', 'Green Corner', true)");
        db.update("""
                insert into product_variants (product_id, size_name, price_cents, stock_qty, low_stock_level, sort_order)
                values (1, 'S', 2500, 1, 1, 0), (1, 'L', 3000, 5, 1, 1)""");
        db.update("insert into delivery_slots (name, start_time, end_time) values ('Morning', '08:00', '11:00')");
        admin = login(PASSWORD).andReturn().getResponse().getCookie("admin_token");
    }

    ResultActions login(String password) throws Exception {
        return send(HttpMethod.POST, "/api/admin/login", Map.of("email", EMAIL, "password", password));
    }

    ResultActions getUrl(String url) throws Exception {
        var request = get(url);
        return mvc.perform(admin == null ? request : request.cookie(admin));
    }

    ResultActions send(HttpMethod method, String url, Object body) throws Exception {
        var request = request(method, url);
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON)
                    .content(body instanceof String text ? text : json.writeValueAsString(body));
        }
        return mvc.perform(admin == null ? request : request.cookie(admin));
    }

    ResultActions upload(String url, byte[] content) throws Exception {
        return mvc.perform(multipart(url).file(new MockMultipartFile("file", "../../evil.exe", "image/png", content))
                .cookie(admin));
    }

    ResultActions order(UUID key, long variantId, int quantity, int expectedTotal) throws Exception {
        return send(HttpMethod.POST, "/api/store/orders", orderBody(key, variantId, quantity, expectedTotal, nextDay()));
    }

    /** Places an order and returns its id. */
    long placedOrder(long variantId, int quantity, int total) throws Exception {
        order(UUID.randomUUID(), variantId, quantity, total);
        return number("select max(id) from orders");
    }

    static Map<String, Object> orderBody(UUID key, long variantId, int quantity, int expectedTotal, LocalDate day) {
        return Map.of("checkoutKey", key, "name", "Dara", "phone", "012 345 678", "address", "Phnom Penh",
                "deliveryDate", day.toString(), "deliverySlotId", 1,
                "items", List.of(Map.of("variantId", variantId, "quantity", quantity)),
                "expectedTotalCents", expectedTotal);
    }

    static LocalDate nextDay() { return LocalDate.now().plusDays(2); }

    JsonNode read(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    long number(String sql) { return db.queryForObject(sql, Long.class); }

    private static EmbeddedPostgres startPostgres() {
        try {
            return EmbeddedPostgres.start();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
