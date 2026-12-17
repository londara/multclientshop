package com.flowershop.order.controller;

import com.flowershop.common.PageQuery;
import com.flowershop.order.dto.CancelOrderRequest;
import com.flowershop.order.dto.CompleteOrderRequest;
import com.flowershop.order.dto.OrderFilters;
import com.flowershop.order.dto.OrderListResponse;
import com.flowershop.order.dto.OrderResponse;
import com.flowershop.order.dto.PendingCountResponse;
import com.flowershop.order.dto.RefundRequest;
import com.flowershop.order.dto.ReopenRequest;
import com.flowershop.order.dto.StatusRequest;
import com.flowershop.order.service.AdminOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin: orders")
@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {
    private final AdminOrderService orders;

    public AdminOrderController(AdminOrderService orders) { this.orders = orders; }

    @Operation(summary = "Find orders", description = """
            Filter by status and date, or search by name, phone or order number.""")
    @GetMapping
    public OrderListResponse find(@ParameterObject OrderFilters filters, @ParameterObject PageQuery page) {
        return orders.find(filters, page);
    }

    @Operation(summary = "Count the new orders", description = """
            Call this every 30 seconds to show an alert for new orders.""")
    @GetMapping("/pending-count")
    public PendingCountResponse pendingCount() {
        return orders.pendingCount();
    }

    @Operation(summary = "Get one order", description = "With its items and history.")
    @GetMapping("/{id}")
    public OrderResponse findOne(@PathVariable long id) {
        return orders.findOne(id);
    }

    @Operation(summary = "Move an order forward", description = """
            pending to preparing, then preparing to delivering. Use complete or cancel to finish it. Code:
            INVALID_STATUS.""")
    @PatchMapping("/{id}/status")
    public OrderResponse changeStatus(@PathVariable long id, @Valid @RequestBody StatusRequest req) {
        return orders.changeStatus(id, req.status());
    }

    @Operation(summary = "Complete an order", description = """
            Only for an order in delivery. Enter the cash received. A note is needed when it is different
            from the total. Codes: NOTE_REQUIRED, INVALID_STATUS.""")
    @PostMapping("/{id}/complete")
    public OrderResponse complete(@PathVariable long id, @Valid @RequestBody CompleteOrderRequest req) {
        return orders.complete(id, req);
    }

    @Operation(summary = "Cancel an order", description = """
            Needs a reason. Before delivery, the stock always returns. During delivery, returnStock
            decides. Codes: REASON_REQUIRED, INVALID_STATUS.""")
    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable long id, @Valid @RequestBody CancelOrderRequest req) {
        return orders.cancel(id, req);
    }

    @Operation(summary = "Record cash given back", description = """
            Only once, for a completed order. Codes: REASON_REQUIRED, INVALID_STATUS, ALREADY_REFUNDED,
            REFUND_TOO_LARGE.""")
    @PostMapping("/{id}/refund")
    public OrderResponse refund(@PathVariable long id, @Valid @RequestBody RefundRequest req) {
        return orders.refund(id, req);
    }

    @Operation(summary = "Reopen a finished order", description = """
            Corrects a mistake: the order goes back to its earlier status. Codes: REASON_REQUIRED,
            INVALID_STATUS, ALREADY_REFUNDED, OUT_OF_STOCK.""")
    @PostMapping("/{id}/reopen")
    public OrderResponse reopen(@PathVariable long id, @Valid @RequestBody ReopenRequest req) {
        return orders.reopen(id, req);
    }
}
