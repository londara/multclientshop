package com.flowershop.product.dto;

import com.flowershop.common.ApiException;

/** The order of the shop list. ProductRepository.findForShop reads the name. */
public enum ProductSort {
    NEWEST, PRICE, BEST_SELLING;

    /** Reads "best-selling" from the URL. */
    public static ProductSort of(String text) {
        for (ProductSort s : values()) {
            if (s.name().toLowerCase().replace('_', '-').equals(text)) return s;
        }
        throw ApiException.badRequest("INVALID_SORT", "ការតម្រៀបត្រូវតែជា newest, price ឬ best-selling");
    }
}
