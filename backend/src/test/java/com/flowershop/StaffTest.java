package com.flowershop;

import org.junit.jupiter.api.*;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;
import java.util.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StaffTest extends ApiTest {
    private static final String STAFF_EMAIL = "staff@example.com";
    private static final String STAFF_PASSWORD = "green-leaf-123";
    private long staffId;

    @BeforeEach
    void addStaff() throws Exception {
        staffId = read(send(HttpMethod.POST, "/api/admin/staff",
                Map.of("fullName", "Sok", "email", STAFF_EMAIL, "password", STAFF_PASSWORD))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("STAFF"))).get("id").asLong();
    }

    @AfterEach
    void removeStaff() {
        db.execute("truncate categories, customers, delivery_slots restart identity cascade");   // they use the author
        db.update("delete from admin_users where role_id = 2");
    }

    @Test
    void staffHandlesOrdersAndStock() throws Exception {
        long order = placedOrder(2, 1, 3000);
        String token = staffToken();
        asStaff(token, HttpMethod.GET, "/api/admin/me", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STAFF")).andExpect(jsonPath("$.fullName").value("Sok"));
        for (String url : new String[]{"orders", "orders/" + order, "orders/pending-count", "products", "products/1",
                "categories", "customers", "variants/1/stock-movements"}) {
            asStaff(token, HttpMethod.GET, "/api/admin/" + url, null).andExpect(status().isOk());
        }
        for (String next : new String[]{"preparing", "delivering"}) {
            asStaff(token, HttpMethod.PATCH, "/api/admin/orders/" + order + "/status", Map.of("status", next))
                    .andExpect(status().isOk());
        }
        asStaff(token, HttpMethod.POST, "/api/admin/orders/" + order + "/complete", Map.of("cashReceivedCents", 3000))
                .andExpect(status().isOk());
        asStaff(token, HttpMethod.POST, "/api/admin/variants/1/stock", Map.of("changeQty", 5, "reason", "restock"))
                .andExpect(status().isOk());
    }

    @Test
    void staffCannotDoAdminWork() throws Exception {
        String token = staffToken();
        for (String url : new String[]{"GET dashboard", "GET settings", "PUT settings", "GET delivery-slots",
                "POST delivery-slots", "GET staff", "POST staff", "PUT staff/" + staffId, "POST products",
                "PUT products/1", "DELETE products/1", "PATCH products/1/visibility", "POST categories",
                "PUT categories/1", "DELETE categories/1", "POST orders/1/refund", "POST orders/1/reopen"}) {
            String[] part = url.split(" ");
            asStaff(token, HttpMethod.valueOf(part[0]), "/api/admin/" + part[1], Map.of())
                    .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
    }

    @Test
    void aStoppedAccountIsLoggedOut() throws Exception {
        String token = staffToken();
        change("Sok", STAFF_EMAIL, false).andExpect(status().isOk()).andExpect(jsonPath("$.active").value(false));
        asStaff(token, HttpMethod.GET, "/api/admin/me", null).andExpect(status().isUnauthorized());
        staffLogin(STAFF_PASSWORD).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("WRONG_LOGIN"));
        change("Sok", STAFF_EMAIL, true);
        asStaff(token, HttpMethod.GET, "/api/admin/me", null).andExpect(status().isUnauthorized());
        staffLogin(STAFF_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void theAdminSetsANewStaffPassword() throws Exception {
        String token = staffToken();
        send(HttpMethod.PUT, "/api/admin/staff/" + staffId + "/password", Map.of("newPassword", "new-flower-456"))
                .andExpect(status().isNoContent());
        asStaff(token, HttpMethod.GET, "/api/admin/me", null).andExpect(status().isUnauthorized());
        staffLogin("new-flower-456").andExpect(status().isOk());
        getUrl("/api/admin/me").andExpect(status().isOk());        // the admin stays logged in
    }

    @Test
    void theAdminAccountIsSafe() throws Exception {
        getUrl("/api/admin/staff").andExpect(jsonPath("$", hasSize(1)));        // the admin is not in this list
        long adminId = number("select id from admin_users where role_id = 1");
        send(HttpMethod.PUT, "/api/admin/staff/" + adminId,
                Map.of("fullName", "X", "email", "x@example.com", "active", false)).andExpect(status().isNotFound());
        change("Sok", EMAIL.toUpperCase(), true).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_USED"));
    }

    @Test
    void everyChangeShowsItsAuthor() throws Exception {
        db.update("update admin_users set full_name = 'Boss' where role_id = 1");
        String token = staffToken();

        // The admin adds a product, then changes only a price
        var size = Map.of("sizeName", "M", "priceCents", 1000, "stockQty", 3, "lowStockLevel", 1);
        var product = read(send(HttpMethod.POST, "/api/admin/products",
                Map.of("name", "Rose", "shopName", "Rose Shop", "shopPhone", "012 222 333", "categoryId", 1, "visible", true, "variants", List.of(size))));
        long id = product.get("id").asLong();
        assertEquals("Boss", product.get("audit").get("createdBy").asString());
        db.update("update products set updated_at = '2020-01-01', updated_by = null where id = ?", id);
        db.update("update product_variants set updated_at = '2020-01-01', updated_by = null where product_id = ?", id);
        var newPrice = Map.of("id", product.get("variants").get(0).get("id").asLong(),
                "sizeName", "M", "priceCents", 1200, "lowStockLevel", 1);
        send(HttpMethod.PUT, "/api/admin/products/" + id,
                Map.of("name", "Rose", "shopName", "Rose Shop", "shopPhone", "012 222 333", "categoryId", 1, "visible", true, "variants", List.of(newPrice)))
                .andExpect(jsonPath("$.audit.updatedBy").value("Boss"))
                .andExpect(jsonPath("$.audit.updatedAt", not(startsWith("2020"))));
        assertEquals(1, number("""
                select count(*) from product_variants v join admin_users u on u.id = v.updated_by
                where u.full_name = 'Boss' and v.updated_at > '2021-01-01' and v.price_cents = 1200"""));

        // A customer orders, and the staff member prepares it
        long order = placedOrder(2, 1, 3000);
        getUrl("/api/admin/orders/" + order).andExpect(jsonPath("$.audit.createdBy").value(nullValue()))
                .andExpect(jsonPath("$.audit.updatedBy").value(nullValue()));
        asStaff(token, HttpMethod.PATCH, "/api/admin/orders/" + order + "/status", Map.of("status", "preparing"))
                .andExpect(jsonPath("$.audit.updatedBy").value("Sok"))
                .andExpect(jsonPath("$.history[0].by").value(nullValue()))
                .andExpect(jsonPath("$.history[1].by").value("Sok"));

        // Stock, category and settings
        asStaff(token, HttpMethod.POST, "/api/admin/variants/1/stock", Map.of("changeQty", 5, "reason", "restock"));
        getUrl("/api/admin/variants/1/stock-movements").andExpect(jsonPath("$.items[0].createdBy").value("Sok"));
        send(HttpMethod.PUT, "/api/admin/categories/1", Map.of("name", "Garden", "active", true))
                .andExpect(jsonPath("$.audit.createdBy").value(nullValue()))
                .andExpect(jsonPath("$.audit.updatedBy").value("Boss"));
        send(HttpMethod.PUT, "/api/admin/settings", Map.of("shopName", "សួនធម្មជាតិ", "deliveryFeeCents", 175,
                "freeDeliveryOn", true, "freeDeliveryMinCents", 3000))
                .andExpect(jsonPath("$.audit.updatedBy").value("Boss")).andExpect(jsonPath("$.shop.deliveryFeeCents").value(175));
        getUrl("/api/admin/staff").andExpect(jsonPath("$[0].audit.createdBy").value("Boss"))
                .andExpect(jsonPath("$[0].lastLoginAt").isNotEmpty());

        // Customers never see the names
        for (String url : new String[]{"shop", "categories", "products", "products/1", "delivery-slots?date=" + nextDay()}) {
            getUrl("/api/store/" + url).andExpect(status().isOk())
                    .andExpect(content().string(not(containsString("Boss")))).andExpect(content().string(not(containsString("audit"))));
        }
    }

    private ResultActions change(String name, String email, boolean active) throws Exception {
        return send(HttpMethod.PUT, "/api/admin/staff/" + staffId,
                Map.of("fullName", name, "email", email, "active", active));
    }

    private ResultActions staffLogin(String password) throws Exception {
        return send(HttpMethod.POST, "/api/admin/login", Map.of("email", STAFF_EMAIL, "password", password));
    }

    private String staffToken() throws Exception {
        return read(staffLogin(STAFF_PASSWORD).andExpect(jsonPath("$.role").value("STAFF"))).get("token").asString();
    }

    private ResultActions asStaff(String token, HttpMethod method, String url, Object body) throws Exception {
        var request = request(method, url).header("Authorization", "Bearer " + token);
        if (body != null) request.contentType("application/json").content(json.writeValueAsString(body));
        return mvc.perform(request);
    }
}
