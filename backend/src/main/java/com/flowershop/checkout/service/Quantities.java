package com.flowershop.checkout.service;

import com.flowershop.checkout.dto.CartItemRequest;
import com.flowershop.common.ApiException;
import java.util.*;

/** Joins repeated sizes. Sorted by id, so two checkouts never block each other. */
final class Quantities {
    private static final int MAX_PER_SIZE = 99;

    private Quantities() {}

    static SortedMap<Long, Integer> of(List<CartItemRequest> items) {
        var quantities = new TreeMap<Long, Integer>();
        items.forEach(i -> quantities.merge(i.variantId(), i.quantity(), Integer::sum));
        if (quantities.values().stream().anyMatch(q -> q > MAX_PER_SIZE))
            throw ApiException.badRequest("INVALID_QUANTITY", "ទំហំមួយអាចកម្ម៉ង់បានច្រើនបំផុត " + MAX_PER_SIZE);
        return quantities;
    }
}
