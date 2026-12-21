package com.flowershop.checkout.controller;

import com.flowershop.checkout.dto.CartRequest;
import com.flowershop.checkout.dto.CartResponse;
import com.flowershop.checkout.dto.CustomerOrderResponse;
import com.flowershop.checkout.dto.OrderHistoryRequest;
import com.flowershop.checkout.dto.OrderPlacedResponse;
import com.flowershop.checkout.dto.PlaceOrderRequest;
import com.flowershop.checkout.dto.TrackingResponse;
import com.flowershop.checkout.service.CartService;
import com.flowershop.checkout.service.StoreOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Shop: cart and orders")
@RestController
@RequestMapping("/api/store")
public class StoreOrderController {
    private final CartService cart;
    private final StoreOrderService orders;

    public StoreOrderController(CartService cart, StoreOrderService orders) {
        this.cart = cart;
        this.orders = orders;
    }

    @Operation(summary = "Check a cart", description = """
            Gives the current prices and total. Nothing is saved, and no stock is held.""")
    @PostMapping("/cart/check")
    public CartResponse checkCart(@Valid @RequestBody CartRequest req) {
        return cart.check(req);
    }

    @Operation(summary = "Place an order", description = """
            Create one checkoutKey (a UUID) for each checkout, and send the same key again after a network
            problem. This way an order is never saved twice. expectedTotalCents is the total the customer
            saw. Codes: OUT_OF_STOCK, TOTAL_CHANGED, ITEM_UNAVAILABLE, SLOT_UNAVAILABLE, DATE_IN_PAST,
            INVALID_PHONE, ORDER_TOO_LARGE.""")
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderPlacedResponse place(@Valid @RequestBody PlaceOrderRequest req) {
        return orders.place(req);
    }

    @Operation(summary = "Find orders by phone or number", description = """
            Give a phone, or an order number such as 1004. A phone returns its last 100 orders, newest
            first; a number returns that one order. No name, phone or address in the answer. Nothing found:
            404 HISTORY_NOT_FOUND. Neither given: 400 SEARCH_REQUIRED. POST, so the phone is never in a URL
            or a log. At most 10 tries in 15 minutes.""")
    @PostMapping("/order-history")
    public List<CustomerOrderResponse> history(@Valid @RequestBody OrderHistoryRequest req) {
        return orders.history(req);
    }

    @Operation(summary = "Track an order", description = "Uses the tracking code from the placed order.")
    @GetMapping("/orders/{trackingCode}")
    public TrackingResponse track(@PathVariable String trackingCode) {
        return orders.track(trackingCode);
    }
}
