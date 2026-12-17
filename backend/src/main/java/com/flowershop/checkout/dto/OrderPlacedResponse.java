package com.flowershop.checkout.dto;

import com.flowershop.order.entity.Order;

public record OrderPlacedResponse(int orderNumber, String trackingCode, int totalCents) {

    public static OrderPlacedResponse of(Order o) {
        return new OrderPlacedResponse(o.getOrderNumber(), o.getTrackingCode(), o.getTotalCents());
    }
}
