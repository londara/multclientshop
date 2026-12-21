package com.flowershop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.transaction.support.TransactionTemplate;
import com.flowershop.product.repository.ProductVariantRepository;
import java.util.*;
import org.springframework.test.web.servlet.ResultActions;
import org.hamcrest.Matchers;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CatalogTest extends ApiTest {
    @Autowired ProductVariantRepository variants;
    @Autowired TransactionTemplate transaction;

    @Test
    void customersSeeProductsForSale() throws Exception {
        getUrl("/api/store/categories").andExpect(jsonPath("$[0].productCount").value(1));
        for (String sort : List.of("newest", "price", "best-selling")) {
            getUrl("/api/store/products?sort=" + sort).andExpect(jsonPath("$.totalItems").value(1))
                    .andExpect(jsonPath("$.items[0].priceCents").value(2500))
                    .andExpect(jsonPath("$.items[0].priceFrom").value(true));
        }
        getUrl("/api/store/products?sort=x").andExpect(status().isBadRequest());
        getUrl("/api/store/products?search=MONST&categoryId=1").andExpect(jsonPath("$.totalItems").value(1));
        getUrl("/api/store/products?search=%25").andExpect(jsonPath("$.totalItems").value(0));
        getUrl("/api/store/products?size=5000").andExpect(jsonPath("$.size").value(100));
        getUrl("/api/store/products/1").andExpect(jsonPath("$.variants", hasSize(2)))
                .andExpect(jsonPath("$.variants[0].soldOut").value(false))
                .andExpect(jsonPath("$.variants[0].stockQty").doesNotExist());
        getUrl("/api/store/products/99").andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        getUrl("/api/store/products/abc").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void hiddenProductsAreNotShown() throws Exception {
        send(HttpMethod.PATCH, "/api/admin/products/1/visibility", Map.of("visible", false))
                .andExpect(status().isNoContent());
        getUrl("/api/store/products").andExpect(jsonPath("$.totalItems").value(0));
        getUrl("/api/store/products/1").andExpect(status().isNotFound());
        getUrl("/api/admin/products").andExpect(jsonPath("$.totalItems").value(1));
        send(HttpMethod.PATCH, "/api/admin/products/1/visibility", Map.of("visible", true));
        db.update("update categories set is_active = false");
        getUrl("/api/store/products/1").andExpect(status().isNotFound());
        getUrl("/api/store/products").andExpect(jsonPath("$.totalItems").value(0));
    }

    /** Each product has its own shop: name and phone are required, and the shop page shows them. */
    @Test
    void productHasItsShop() throws Exception {
        var sizes = List.of(Map.of("sizeName", "S", "priceCents", 500, "stockQty", 4, "lowStockLevel", 2));
        var created = read(send(HttpMethod.POST, "/api/admin/products", product("Rose", sizes))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shopName").value("Green Corner"))
                .andExpect(jsonPath("$.shopPhone").value("+85512222333")));
        long id = created.get("id").asLong();
        getUrl("/api/admin/products?search=Rose").andExpect(jsonPath("$.items[0].shopName").value("Green Corner"));
        getUrl("/api/store/products/" + id).andExpect(jsonPath("$.shopName").value("Green Corner"))
                .andExpect(jsonPath("$.shopPhone").value("+85512222333"));

        var noShop = new HashMap<>(product("Lily", sizes));
        noShop.remove("shopName");
        noShop.put("shopPhone", "");
        send(HttpMethod.POST, "/api/admin/products", noShop).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.shopName").exists()).andExpect(jsonPath("$.fields.shopPhone").exists());
        var wrongPhone = new HashMap<>(product("Lily", sizes));
        wrongPhone.put("shopPhone", "12");
        send(HttpMethod.POST, "/api/admin/products", wrongPhone).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PHONE"));

        // The admin list can show the products of one shop
        var otherShop = new HashMap<>(product("Tulip", sizes));
        otherShop.put("shopName", "Sokha");
        send(HttpMethod.POST, "/api/admin/products", otherShop).andExpect(status().isCreated());
        getUrl("/api/admin/products/shops").andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0]").value("Green Corner")).andExpect(jsonPath("$[1]").value("Sokha"));
        getUrl("/api/admin/products?shop=Sokha").andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Tulip"));
        getUrl("/api/admin/products?shop=Nobody").andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void adminAddsAndEditsAProduct() throws Exception {
        var created = read(send(HttpMethod.POST, "/api/admin/products", product("Rose",
                List.of(Map.of("sizeName", "S", "priceCents", 500, "stockQty", 4, "lowStockLevel", 2),
                        Map.of("sizeName", "M", "priceCents", 900, "stockQty", 0, "lowStockLevel", 2))))
                .andExpect(status().isCreated()));
        long id = created.get("id").asLong();
        long small = created.get("variants").get(0).get("id").asLong();
        assertEquals(1, number("select count(*) from stock_movements where reason = 'restock'"));

        // S gets a new price, M is removed, L is new
        send(HttpMethod.PUT, "/api/admin/products/" + id, product("Red rose",
                List.of(Map.of("id", small, "sizeName", "S", "priceCents", 600, "lowStockLevel", 2),
                        Map.of("sizeName", "L", "priceCents", 1500, "lowStockLevel", 2))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variants[*].sizeName", contains("S", "L")))
                .andExpect(jsonPath("$.variants[0].stockQty").value(4));
        // M comes back under its old id
        send(HttpMethod.PUT, "/api/admin/products/" + id, product("Red rose",
                List.of(Map.of("sizeName", "m", "priceCents", 900, "lowStockLevel", 2)))).andExpect(status().isOk());
        assertEquals(3, number("select count(*) from product_variants where product_id = " + id));

        send(HttpMethod.DELETE, "/api/admin/products/" + id, null).andExpect(status().isNoContent());
        getUrl("/api/admin/products/" + id).andExpect(status().isNotFound());
    }

    @Test
    void wrongProductsAreRefused() throws Exception {
        var size = Map.of("sizeName", "S", "priceCents", 500, "stockQty", 4, "lowStockLevel", 2);
        send(HttpMethod.POST, "/api/admin/products", product("X", List.of(size, size)))
                .andExpect(jsonPath("$.code").value("DUPLICATE_SIZE"));
        send(HttpMethod.POST, "/api/admin/products", product("", List.of()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.fields.name").exists()).andExpect(jsonPath("$.fields.variants").exists());
        send(HttpMethod.POST, "/api/admin/products", "{broken").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void stockChangesAreRecorded() throws Exception {
        changeStock(20, "restock", 200).andExpect(jsonPath("$.stockQty").value(21));
        changeStock(-22, "correction", 409);
        changeStock(0, "restock", 400);
        changeStock(5, "order", 400);
        getUrl("/api/admin/variants/1/stock-movements").andExpect(jsonPath("$.items[0].changeQty").value(20))
                .andExpect(jsonPath("$.items", hasSize(1)));
        getUrl("/api/admin/products?stock=low").andExpect(jsonPath("$.totalItems").value(0));
        changeStock(-21, "correction", 200);
        getUrl("/api/admin/products?stock=low").andExpect(jsonPath("$.totalItems").value(1));
        getUrl("/api/admin/products?stock=out").andExpect(jsonPath("$.totalItems").value(1));
    }

    /** The admin has a product open while a customer buys one. The sale must not be lost. */
    @Test
    void editingAPriceNeverOverwritesStock() {
        transaction.executeWithoutResult(t -> {
            var size = variants.findById(2L).orElseThrow();       // reads stock 5
            var other = new Thread(() -> transaction.executeWithoutResult(x -> variants.changeStock(2, -1)));
            other.start();
            try { other.join(); } catch (InterruptedException e) { throw new IllegalStateException(e); }
            size.update("L", 9900, 1, 1);
        });
        assertEquals(4, number("select stock_qty from product_variants where id = 2"));
        assertEquals(9900, number("select price_cents from product_variants where id = 2"));
    }

    @Test
    void categories() throws Exception {
        var body = Map.of("name", "Pots", "active", true, "sortOrder", 2);
        long id = read(send(HttpMethod.POST, "/api/admin/categories", body).andExpect(status().isCreated())).get("id").asLong();
        send(HttpMethod.POST, "/api/admin/categories", Map.of("name", "pots", "active", true))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("NAME_USED"));
        send(HttpMethod.PUT, "/api/admin/categories/" + id, body).andExpect(status().isOk());
        send(HttpMethod.DELETE, "/api/admin/categories/1", null).andExpect(jsonPath("$.code").value("CATEGORY_IN_USE"));
        send(HttpMethod.DELETE, "/api/admin/categories/" + id, null).andExpect(status().isNoContent());
        getUrl("/api/admin/categories").andExpect(jsonPath("$", hasSize(1)));
    }

    private ResultActions changeStock(int change, String reason, int expected)
            throws Exception {
        return send(HttpMethod.POST, "/api/admin/variants/1/stock", Map.of("changeQty", change, "reason", reason))
                .andExpect(status().is(expected));
    }

    private static Map<String, Object> product(String name, List<?> sizes) {
        return Map.of("name", name, "shopName", "Green Corner", "shopPhone", "012 222 333", "categoryId", 1, "visible", true, "variants", sizes);
    }

    @Test
    void messagesAreKhmer() throws Exception {
        String khmer = "(?s).*[\\u1780-\\u17FF].*";
        String[] bodies = {"{\"name\": \"\"}", "{broken"};
        for (String body : bodies) {
            send(HttpMethod.POST, "/api/admin/products", body).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail", Matchers.matchesRegex(khmer)));
        }
        send(HttpMethod.POST, "/api/admin/products", bodies[0])
                .andExpect(jsonPath("$.fields.name").value("ត្រូវតែបញ្ចូល"));
        getUrl("/api/store/products/999").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("រកមិនឃើញផលិតផលទេ"));
        getUrl("/api/store/products/abc").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("សំណើមិនត្រឹមត្រូវ"));
    }

    @Test
    void listsAreSortedPagedAndCounted() throws Exception {
        db.update("insert into products (category_id, name, is_visible) values (1, 'Cactus', true)");
        db.update("""
                insert into product_variants (product_id, size_name, price_cents, stock_qty, low_stock_level)
                values (2, 'S', 1000, 9, 1)""");
        placedOrder(2, 1, 3000);
        db.update("update orders set status = 'completed', cash_received_cents = total_cents, cash_received_at = now()");

        getUrl("/api/store/products?sort=newest").andExpect(jsonPath("$.items[0].name").value("Cactus"));
        getUrl("/api/store/products?sort=price").andExpect(jsonPath("$.items[0].name").value("Cactus"));
        getUrl("/api/store/products?sort=best-selling").andExpect(jsonPath("$.items[0].name").value("Monstera"));
        getUrl("/api/store/products?size=1&page=1").andExpect(jsonPath("$.items[0].name").value("Monstera"))
                .andExpect(jsonPath("$.totalItems").value(2)).andExpect(jsonPath("$.totalPages").value(2));
        getUrl("/api/store/products?categoryId=99").andExpect(jsonPath("$.totalItems").value(0));
        getUrl("/api/admin/products?search=cac").andExpect(jsonPath("$.items[0].minPriceCents").value(1000))
                .andExpect(jsonPath("$.totalItems").value(1));

        getUrl("/api/admin/customers").andExpect(jsonPath("$.totalCustomers").value(1))
                .andExpect(jsonPath("$.newThisMonth").value(1)).andExpect(jsonPath("$.frequentCustomers").value(0))
                .andExpect(jsonPath("$.customers.items[0].orderCount").value(1))
                .andExpect(jsonPath("$.customers.items[0].frequent").value(false));
        getUrl("/api/admin/customers?search=+855 12 345").andExpect(jsonPath("$.customers.totalItems").value(1));
        getUrl("/api/admin/customers?search=nobody").andExpect(jsonPath("$.customers.totalItems").value(0))
                .andExpect(jsonPath("$.totalCustomers").value(1));
    }
}
