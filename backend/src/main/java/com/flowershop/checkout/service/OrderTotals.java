package com.flowershop.checkout.service;

import com.flowershop.common.ApiException;
import com.flowershop.settings.entity.ShopSettings;

/** The same calculation for the cart and for checkout. */
public record OrderTotals(int subtotalCents, int deliveryFeeCents, int totalCents) {
    private static final long MAX_TOTAL = 1_000_000_000;

    public static OrderTotals of(long subtotalCents, ShopSettings settings) {
        if (subtotalCents > MAX_TOTAL)
            throw ApiException.badRequest("ORDER_TOO_LARGE", "ការកម្ម៉ង់ធំពេក");
        int subtotal = (int) subtotalCents;
        int fee = subtotal == 0 ? 0 : settings.deliveryFeeFor(subtotal);
        return new OrderTotals(subtotal, fee, subtotal + fee);
    }
}
