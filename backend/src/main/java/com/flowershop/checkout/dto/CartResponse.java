package com.flowershop.checkout.dto;

import java.util.List;

/** The totals include only the items that are available. */
public record CartResponse(List<Item> items, int subtotalCents, int deliveryFeeCents, int totalCents) {

    public record Item(Long variantId, Long productId, String name, String size, String imageUrl,
                       int unitPriceCents, int quantity, boolean available) {

        /** A size that does not exist, for example from a very old cart. */
        public static Item unknown(Long variantId, int quantity) {
            return new Item(variantId, null, null, null, null, 0, quantity, false);
        }
    }
}
