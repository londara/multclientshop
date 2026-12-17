package com.flowershop;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CheckoutTest extends ApiTest {

    @Test
    void cartShowsCurrentPrices() throws Exception {
        var cart = Map.of("items", List.of(Map.of("variantId", 1, "quantity", 1), Map.of("variantId", 99, "quantity", 1)));
        send(HttpMethod.POST, "/api/store/cart/check", cart).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].available").value(true))
                .andExpect(jsonPath("$.items[1].available").value(false))
                .andExpect(jsonPath("$.deliveryFeeCents").value(200)).andExpect(jsonPath("$.totalCents").value(2700));
        var tooMany = Map.of("items", List.of(Map.of("variantId", 1, "quantity", 2)));
        send(HttpMethod.POST, "/api/store/cart/check", tooMany).andExpect(jsonPath("$.items[0].available").value(false))
                .andExpect(jsonPath("$.totalCents").value(0));
    }

    @Test
    void orderIsSavedAndCanBeTracked() throws Exception {
        var placed = read(order(UUID.randomUUID(), 2, 1, 3000).andExpect(status().isCreated()));   // $30: free delivery
        assertEquals(4, number("select stock_qty from product_variants where id = 2"));
        assertEquals(-1, number("select sum(change_qty) from stock_movements"));
        admin = null;
        getUrl("/api/store/orders/" + placed.get("trackingCode").asString()).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("pending")).andExpect(jsonPath("$.totalCents").value(3000))
                .andExpect(jsonPath("$.contactPhone").doesNotExist());
        getUrl("/api/store/orders/" + placed.get("orderNumber").asString()).andExpect(status().isNotFound());
    }

    @Test
    void wrongOrdersAreRefused() throws Exception {
        order(UUID.randomUUID(), 1, 1, 2600).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("TOTAL_CHANGED"));
        order(UUID.randomUUID(), 1, 2, 5000).andExpect(jsonPath("$.code").value("OUT_OF_STOCK"));
        order(UUID.randomUUID(), 99, 1, 1).andExpect(jsonPath("$.code").value("ITEM_UNAVAILABLE"));
        order(UUID.randomUUID(), 1, 0, 1).andExpect(jsonPath("$.code").value("INVALID_INPUT"));
        var past = orderBody(UUID.randomUUID(), 1, 1, 2700, LocalDate.now().minusDays(2));
        send(HttpMethod.POST, "/api/store/orders", past).andExpect(jsonPath("$.code").value("SLOT_UNAVAILABLE"));
        var phone = new HashMap<>(orderBody(UUID.randomUUID(), 1, 1, 2700, nextDay()));
        phone.put("phone", "123");
        send(HttpMethod.POST, "/api/store/orders", phone).andExpect(jsonPath("$.code").value("INVALID_PHONE"));
        assertEquals(0, number("select count(*) from orders"));
        assertEquals(1, number("select stock_qty from product_variants where id = 1"));
    }

    @Test
    void doubleClickMakesOneOrder() throws Exception {
        UUID key = UUID.randomUUID();
        for (int status : atTheSameTime(() -> order(key, 1, 1, 2700).andReturn().getResponse().getStatus()))
            assertEquals(201, status);
        assertEquals(1, number("select count(*) from orders"));
        assertEquals(0, number("select stock_qty from product_variants where id = 1"));
    }

    @Test
    void lastPlantIsSoldOnce() throws Exception {
        var answers = atTheSameTime(() -> order(UUID.randomUUID(), 1, 1, 2700).andReturn().getResponse().getStatus());
        assertEquals(1, Collections.frequency(answers, 201));
        assertEquals(7, Collections.frequency(answers, 409));
        assertEquals(1, number("select count(*) from orders"));
    }

    private static List<Integer> atTheSameTime(Callable<Integer> work) throws Exception {
        var pool = Executors.newFixedThreadPool(8);
        try {
            var answers = new ArrayList<Integer>();
            for (var answer : pool.invokeAll(Collections.nCopies(8, work))) answers.add(answer.get());
            return answers;
        } finally {
            pool.shutdown();
        }
    }
}
