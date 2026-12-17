package com.flowershop.order.dto;

import com.flowershop.order.entity.OrderItem;

public record OrderItemResponse(String name, String size, int unitPriceCents, int quantity, int lineTotalCents) {

    public static OrderItemResponse of(OrderItem i) {
        return new OrderItemResponse(i.getProductName(), i.getSizeName(), i.getUnitPriceCents(),
                i.getQuantity(), i.getLineTotalCents());
    }
}
