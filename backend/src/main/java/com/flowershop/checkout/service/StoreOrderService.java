package com.flowershop.checkout.service;

import com.flowershop.checkout.dto.CartItemRequest;
import com.flowershop.checkout.dto.CustomerOrderResponse;
import com.flowershop.checkout.dto.OrderHistoryRequest;
import com.flowershop.checkout.dto.OrderPlacedResponse;
import com.flowershop.checkout.dto.PlaceOrderRequest;
import com.flowershop.checkout.dto.TrackingResponse;
import com.flowershop.common.ApiException;
import com.flowershop.customer.repository.CustomerRepository;
import com.flowershop.customer.service.PhoneNumber;
import com.flowershop.order.entity.Order;
import com.flowershop.order.repository.OrderRepository;
import com.flowershop.redis.SoldOutMarks;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Orders for customers: a fast check before checkout, tracking, and the history of one phone. */
@Service
public class StoreOrderService {
    private final CheckoutService checkout;
    private final OrderRepository orders;
    private final SoldOutMarks soldOut;
    private final CustomerRepository customers;

    public StoreOrderService(CheckoutService checkout, OrderRepository orders, SoldOutMarks soldOut,
                             CustomerRepository customers) {
        this.checkout = checkout;
        this.orders = orders;
        this.soldOut = soldOut;
        this.customers = customers;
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

    /**
     * Finds orders by phone (its last 100, newest first) or by order number (that one order).
     * The answer has no name, phone or address. Few tries are allowed, see RateLimitConfig.
     */
    @Transactional(readOnly = true)
    public List<CustomerOrderResponse> history(OrderHistoryRequest req) {
        List<Order> found;
        if (req.phone() != null && !req.phone().isBlank()) {
            String phone = PhoneNumber.standardize(req.phone());
            found = customers.findByPhone(phone)
                    .map(c -> orders.findTop100ByCustomerIdOrderByIdDesc(c.getId())).orElse(List.of());
        } else if (req.orderNumber() != null) {
            found = orders.findByOrderNumber(req.orderNumber()).map(List::of).orElse(List.of());
        } else {
            throw ApiException.badRequest("SEARCH_REQUIRED", "សូមបញ្ចូលលេខទូរស័ព្ទ ឬលេខការកុម្ម៉ង់");
        }
        if (found.isEmpty())
            throw new ApiException(HttpStatus.NOT_FOUND, "HISTORY_NOT_FOUND", "រកមិនឃើញការកុម្ម៉ង់ទេ។ សូមពិនិត្យម្តងទៀត");
        return found.stream().map(CustomerOrderResponse::of).toList();
    }
}
