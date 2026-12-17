package com.flowershop.catalog.dto;

/** priceFrom is true when the sizes have different prices, so the card can show "from". */
public record ProductCardResponse(Long id, String name, String unitLabel, String imageUrl,
                                  int priceCents, boolean priceFrom, boolean soldOut) {}
