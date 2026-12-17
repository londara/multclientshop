package com.flowershop.checkout.service;

import com.flowershop.checkout.dto.CartItemRequest;
import com.flowershop.checkout.dto.OrderPlacedResponse;
import com.flowershop.checkout.dto.PlaceOrderRequest;
import com.flowershop.checkout.dto.TrackingResponse;
import com.flowershop.common.ApiException;
import com.flowershop.order.repository.OrderRepository;
import com.flowershop.redis.SoldOutMarks;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Orders for customers: a fast check before checkout, and tracking. */
@Service
public class StoreOrderService {
    private final CheckoutService checkout;
    private final OrderRepository orders;
    private final SoldOutMarks soldOut;

    public StoreOrderService(CheckoutService checkout, OrderRepository orders, SoldOutMarks soldOut) {
        this.checkout = checkout;
        this.orders = orders;
        this.soldOut = soldOut;
    }

    /** Not transactional: after a failed checkout, the first order is read in a new transaction. */
    public OrderPlacedResponse place(PlaceOrderRequest req) {
        try {
            // Fast answer from Redis, before a PostgreSQL transaction starts
            if (soldOut.anySoldOut(req.items().stream().map(CartItemRequest::variantId).toList()))
                throw ApiException.conflict("OUT_OF_STOCK", "មានទំនិញមួយអស់ស្តុកហើយ");
            return checkout.placeOrder(req);
        } catch (DataIntegrityViolationException | ApiException e) {
            // Two clicks at the same moment: if the first one worked, return that order
            return orders.findByCheckoutKey(req.checkoutKey()).map(OrderPlacedResponse::of).orElseThrow(() -> e);
        }
    }

    @Transactional(readOnly = true)
    public TrackingResponse track(String trackingCode) {
        return orders.findByTrackingCode(trackingCode).map(TrackingResponse::of)
                .orElseThrow(() -> ApiException.notFound("ការកម្ម៉ង់"));
    }
}
