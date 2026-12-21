package com.flowershop.checkout.dto;

import com.flowershop.order.dto.OrderItemResponse;
import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** One order in the customer's history. Like tracking: no phone number, address or private notes. */
public record CustomerOrderResponse(int orderNumber, String trackingCode, OrderStatus status,
                                    LocalDate deliveryDate, String deliveryTime,
                                    List<OrderItemResponse> items, int totalCents, Instant createdAt) {

    public static CustomerOrderResponse of(Order o) {
        return new CustomerOrderResponse(o.getOrderNumber(), o.getTrackingCode(), o.getStatus(),
                o.getDeliveryDate(), o.getSlotLabel(),
                o.getItems().stream().map(OrderItemResponse::of).toList(), o.getTotalCents(), o.getCreatedAt());
    }
}
