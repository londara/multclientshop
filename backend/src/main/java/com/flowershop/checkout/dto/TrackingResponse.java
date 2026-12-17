package com.flowershop.checkout.dto;

import com.flowershop.order.dto.OrderItemResponse;
import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderStatus;
import java.time.*;
import java.util.List;

/** What the customer sees. It has no phone number, address or private notes. */
public record TrackingResponse(int orderNumber, OrderStatus status, LocalDate deliveryDate, String deliveryTime,
                               List<OrderItemResponse> items, int subtotalCents, int deliveryFeeCents,
                               int totalCents, Instant createdAt) {

    public static TrackingResponse of(Order o) {
        return new TrackingResponse(o.getOrderNumber(), o.getStatus(), o.getDeliveryDate(), o.getSlotLabel(),
                o.getItems().stream().map(OrderItemResponse::of).toList(),
                o.getSubtotalCents(), o.getDeliveryFeeCents(), o.getTotalCents(), o.getCreatedAt());
    }
}
