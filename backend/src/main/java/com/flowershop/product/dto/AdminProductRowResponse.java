package com.flowershop.product.dto;

public record AdminProductRowResponse(Long id, String name, String categoryName, String imageUrl,
                                      int minPriceCents, int maxPriceCents, long totalStock,
                                      boolean lowStock, boolean visible) {}
