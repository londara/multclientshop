package com.flowershop.order.dto;

import com.flowershop.order.entity.OrderItem;

/** An order line for the admin pages: it also has the shop. Customers get OrderItemResponse. */
public record AdminOrderItemResponse(String name, String shopName, String size, int unitPriceCents, int quantity,
                                     int lineTotalCents) {

    public static AdminOrderItemResponse of(OrderItem i) {
        return new AdminOrderItemResponse(i.getProductName(), i.getShopName(), i.getSizeName(), i.getUnitPriceCents(),
                i.getQuantity(), i.getLineTotalCents());
    }
}
