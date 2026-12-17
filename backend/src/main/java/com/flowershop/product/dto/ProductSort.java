package com.flowershop.product.dto;

import com.flowershop.common.ApiException;

public enum ProductSort {
    NEWEST("p.id desc"),
    PRICE("v.min_price, p.id desc"),
    BEST_SELLING("""
            (select coalesce(sum(oi.quantity), 0) from order_items oi
             join orders o on o.id = oi.order_id and o.status = 'completed'
             join product_variants pv on pv.id = oi.variant_id
             where pv.product_id = p.id) desc, p.id desc""");

    private final String sql;

    ProductSort(String sql) { this.sql = sql; }

    public String sql() { return sql; }

    /** Reads "best-selling" from the URL. */
    public static ProductSort of(String text) {
        for (ProductSort s : values()) {
            if (s.name().toLowerCase().replace('_', '-').equals(text)) return s;
        }
        throw ApiException.badRequest("INVALID_SORT", "ការតម្រៀបត្រូវតែជា newest, price ឬ best-selling");
    }
}
