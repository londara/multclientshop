package com.flowershop;

import org.junit.jupiter.api.*;
import org.springframework.http.HttpMethod;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SettingsAndImageTest extends ApiTest {
    /** A real 1 x 1 pixel WebP image. */
    private static final byte[] WEBP = Base64.getDecoder().decode(
            "UklGRiIAAABXRUJQVlA4IBYAAAAwAQCdASoBAAEADsD+JaQAA3AAAAAA");

    @BeforeEach
    void emptyUploads() throws IOException {
        if (!Files.exists(UPLOADS)) return;
        try (var files = Files.walk(UPLOADS)) {
            files.filter(Files::isRegularFile).forEach(f -> f.toFile().delete());
        }
    }

    @Test
    void settings() throws Exception {
        var body = new HashMap<String, Object>(Map.of("shopName", "សួនធម្មជាតិ", "themePrimary", "#283618",
                "deliveryFeeCents", 150, "freeDeliveryOn", false, "freeDeliveryMinCents", 0,
                "facebookUrl", "https://facebook.com/shop"));
        send(HttpMethod.PUT, "/api/admin/settings", body).andExpect(status().isOk());
        getUrl("/api/store/shop").andExpect(jsonPath("$.deliveryFeeCents").value(150))
                .andExpect(jsonPath("$.shopName").value("សួនធម្មជាតិ"));
        body.put("facebookUrl", "javascript:alert(1)");
        body.put("themePrimary", "red");
        send(HttpMethod.PUT, "/api/admin/settings", body).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields", allOf(hasKey("facebookUrl"), hasKey("themePrimary"))));
    }

    @Test
    void deliverySlots() throws Exception {
        var body = new HashMap<String, Object>(Map.of("name", "Evening", "startTime", "17:00", "endTime", "19:00", "active", true, "sortOrder", 2));
        long id = read(send(HttpMethod.POST, "/api/admin/delivery-slots", body).andExpect(status().isCreated())).get("id").asLong();
        getUrl("/api/store/delivery-slots?date=" + nextDay()).andExpect(jsonPath("$", hasSize(2)));
        body.put("active", false);
        send(HttpMethod.PUT, "/api/admin/delivery-slots/" + id, body).andExpect(status().isOk());
        getUrl("/api/store/delivery-slots?date=" + nextDay()).andExpect(jsonPath("$", hasSize(1)));
        getUrl("/api/admin/delivery-slots").andExpect(jsonPath("$", hasSize(2)));
        getUrl("/api/store/delivery-slots?date=" + LocalDate.now().minusDays(2)).andExpect(status().isBadRequest());
        body.put("endTime", "16:00");
        send(HttpMethod.PUT, "/api/admin/delivery-slots/" + id, body).andExpect(jsonPath("$.code").value("INVALID_TIME"));
    }

    @Test
    void photosAreSavedOrderedAndDeleted() throws Exception {
        var first = read(upload("/api/admin/products/1/images", image("jpg", 1200, 900)).andExpect(status().isCreated()));
        var second = read(upload("/api/admin/products/1/images", image("png", 100, 100)).andExpect(status().isCreated()));
        var third = read(upload("/api/admin/products/1/images", WEBP).andExpect(status().isCreated()));
        assertTrue(first.get("imageUrl").asString().matches("/images/products/[0-9a-f]{32}\\.jpg"));
        assertTrue(second.get("smallImageUrl").asString().endsWith("_small.png"));     // keeps transparency
        assertTrue(third.get("imageUrl").asString().endsWith(".webp"));
        getUrl(first.get("imageUrl").asString()).andExpect(status().isOk());
        var small = ImageIO.read(new ByteArrayInputStream(
                getUrl(first.get("smallImageUrl").asString()).andReturn().getResponse().getContentAsByteArray()));
        assertEquals(600, small.getWidth());
        assertEquals(450, small.getHeight());

        long a = first.get("id").asLong(), b = second.get("id").asLong(), c = third.get("id").asLong();
        send(HttpMethod.PUT, "/api/admin/products/1/images/order", Map.of("imageIds", List.of(b, a))).andExpect(status().isBadRequest());
        send(HttpMethod.PUT, "/api/admin/products/1/images/order", Map.of("imageIds", List.of(b, c, a))).andExpect(status().isNoContent());
        getUrl("/api/store/products").andExpect(jsonPath("$.items[0].imageUrl").value(second.get("smallImageUrl").asString()));

        send(HttpMethod.DELETE, "/api/admin/products/1/images/" + a, null).andExpect(status().isNoContent());
        getUrl(first.get("imageUrl").asString()).andExpect(status().isNotFound());
        assertEquals(4, savedFiles());
    }

    @Test
    void replacedImagesAreDeleted() throws Exception {
        for (String url : List.of("settings/images/logo", "settings/images/hero", "categories/1/image", "me/avatar")) {
            emptyUploads();
            upload("/api/admin/" + url, image("jpg", 50, 50)).andExpect(status().isOk());
            upload("/api/admin/" + url, image("jpg", 50, 50)).andExpect(status().isOk());
            assertEquals(2, savedFiles(), url);       // one image and its small copy
        }
        upload("/api/admin/settings/images/other", image("jpg", 50, 50)).andExpect(status().isBadRequest());
    }

    @Test
    void wrongFilesAreRefused() throws Exception {
        upload("/api/admin/products/1/images", "<script>alert(1)</script>".getBytes())
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_IMAGE"));
        upload("/api/admin/products/1/images", image("gif", 10, 10)).andExpect(jsonPath("$.code").value("INVALID_IMAGE"));
        upload("/api/admin/products/1/images", image("png", 8001, 1)).andExpect(jsonPath("$.code").value("IMAGE_TOO_LARGE"));
        byte[] cut = Arrays.copyOf(image("png", 300, 300), 60);
        upload("/api/admin/products/1/images", cut).andExpect(jsonPath("$.code").value("INVALID_IMAGE"));
        upload("/api/admin/products/99/images", image("png", 10, 10)).andExpect(status().isNotFound());
        assertEquals(0, savedFiles());
        getUrl("/images/../application.yaml").andExpect(status().is4xxClientError());
    }

    private static byte[] image(String format, int width, int height) throws IOException {
        var image = new BufferedImage(width, height,
                format.equals("png") ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        var bytes = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(image, format, bytes));
        return bytes.toByteArray();
    }

    private static long savedFiles() throws IOException {
        if (!Files.exists(UPLOADS)) return 0;
        try (var files = Files.walk(UPLOADS)) {
            return files.filter(Files::isRegularFile).count();
        }
    }
}
