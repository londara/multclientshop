package com.flowershop;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.ResultActions;
import java.util.*;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdminOrderTest extends ApiTest {

    @Test
    void fromPendingToCompletedAndRefund() throws Exception {
        long id = placedOrder(1, 1, 2700);
        getUrl("/api/admin/orders/pending-count").andExpect(jsonPath("$.pending").value(1))
                .andExpect(jsonPath("$.newestOrderId").value(id));
        changeStatus(id, "delivering", 409);                                                  // a step was skipped
        action(id, "complete", Map.of("cashReceivedCents", 2700), 409);
        changeStatus(id, "preparing", 200);
        changeStatus(id, "completed", 400);
        changeStatus(id, "delivering", 200);
        action(id, "complete", Map.of("cashReceivedCents", 2600), 400).andExpect(jsonPath("$.code").value("NOTE_REQUIRED"));
        action(id, "refund", Map.of("amountCents", 100, "reason", "x"), 409);
        action(id, "complete", Map.of("cashReceivedCents", 2700), 200).andExpect(jsonPath("$.status").value("completed"))
                .andExpect(jsonPath("$.history", hasSize(4)));
        action(id, "refund", Map.of("amountCents", 2701, "reason", "x"), 400);
        action(id, "refund", Map.of("amountCents", 700, "reason", "Damaged"), 200);
        action(id, "refund", Map.of("amountCents", 1, "reason", "x"), 409);
        getUrl("/api/admin/orders/" + id).andExpect(jsonPath("$.items[0].shopName").value("Green Corner"));
        action(id, "reopen", Map.of("reason", "x"), 409);

        getUrl("/api/admin/dashboard").andExpect(jsonPath("$.revenueThisMonthCents").value(2000))
                .andExpect(jsonPath("$.ordersToday").value(1)).andExpect(jsonPath("$.waiting").value(0))
                .andExpect(jsonPath("$.lowStockCount").value(1)).andExpect(jsonPath("$.latestOrders", hasSize(1)));
        getUrl("/api/admin/customers?search=012 345").andExpect(jsonPath("$.customers.items[0].totalSpentCents").value(2000))
                .andExpect(jsonPath("$.newThisMonth").value(1)).andExpect(jsonPath("$.frequentCustomers").value(0));
        getUrl("/api/admin/customers?search=dar").andExpect(jsonPath("$.customers.totalItems").value(1));
        getUrl("/api/admin/customers/1").andExpect(jsonPath("$.orders", hasSize(1)));
    }

    @Test
    void cancelReturnsStock() throws Exception {
        long id = placedOrder(1, 1, 2700);
        action(id, "cancel", Map.of("reason", " ", "returnStock", false), 400);
        action(id, "cancel", Map.of("reason", "No answer", "returnStock", false), 200);
        assertEquals(1, stock());
        action(id, "cancel", Map.of("reason", "again", "returnStock", true), 409);
        assertEquals(1, stock());
    }

    @Test
    void cancelDuringDeliveryAsksAboutStock() throws Exception {
        long id = placedOrder(1, 1, 2700);
        changeStatus(id, "preparing", 200);
        changeStatus(id, "delivering", 200);
        action(id, "cancel", Map.of("reason", "Broken", "returnStock", false), 200);
        assertEquals(0, stock());
        action(id, "reopen", Map.of("reason", "Mistake"), 200).andExpect(jsonPath("$.status").value("delivering"));
        assertEquals(0, stock());                                                       // it never came back
        action(id, "cancel", Map.of("reason", "Refused", "returnStock", true), 200);
        assertEquals(1, stock());
    }

    @Test
    void reopenCorrectsAMistake() throws Exception {
        long id = placedOrder(1, 1, 2700);
        action(id, "reopen", Map.of("reason", "x"), 409);
        action(id, "cancel", Map.of("reason", "Mistake", "returnStock", true), 200);
        action(id, "reopen", Map.of("reason", "Wrong order"), 200).andExpect(jsonPath("$.status").value("pending"))
                .andExpect(jsonPath("$.cancelReason").isEmpty());
        assertEquals(0, stock());

        action(id, "cancel", Map.of("reason", "Again", "returnStock", true), 200);
        placedOrder(1, 1, 2700);                                                        // sold to someone else
        action(id, "reopen", Map.of("reason", "x"), 409).andExpect(jsonPath("$.code").value("OUT_OF_STOCK"));
        getUrl("/api/admin/orders/" + id).andExpect(jsonPath("$.status").value("cancelled"));
    }

    @Test
    void ordersCanBeFiltered() throws Exception {
        long id = placedOrder(2, 1, 3000);
        long number = number("select order_number from orders where id = " + id);
        for (String search : List.of("", "dara", "012345678", "#ORD-" + number, "" + number))
            mvcSearch(search, 1);
        mvcSearch("nobody", 0);
        getUrl("/api/admin/orders?status=completed").andExpect(jsonPath("$.orders.totalItems").value(0))
                .andExpect(jsonPath("$.statusCounts.pending").value(1)).andExpect(jsonPath("$.statusCounts.completed").value(0));
        getUrl("/api/admin/orders?from=2020-01-01&to=2020-01-02").andExpect(jsonPath("$.orders.totalItems").value(0));
        getUrl("/api/admin/orders?from=2020-01-01").andExpect(jsonPath("$.orders.totalItems").value(1));
        getUrl("/api/admin/orders?status=wrong").andExpect(status().isBadRequest());
        getUrl("/api/admin/orders/999").andExpect(status().isNotFound());
    }

    private void mvcSearch(String search, int expected) throws Exception {
        mvc.perform(MockMvcRequestBuilders.get("/api/admin/orders")
                .param("search", search).cookie(admin)).andExpect(jsonPath("$.orders.totalItems").value(expected));
    }

    private void changeStatus(long id, String next, int expected) throws Exception {
        send(HttpMethod.PATCH, "/api/admin/orders/" + id + "/status", Map.of("status", next))
                .andExpect(status().is(expected));
    }

    private ResultActions action(long id, String name, Object body, int expected) throws Exception {
        return send(HttpMethod.POST, "/api/admin/orders/" + id + "/" + name, body).andExpect(status().is(expected));
    }

    private long stock() { return number("select stock_qty from product_variants where id = 1"); }
}
