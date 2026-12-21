package com.flowershop.catalog.dto;

import java.util.List;

public record ProductPageResponse(Long id, Long categoryId, String categoryName, String name,
                                  String shopName, String shopPhone, String description,
                                  String unitLabel, String careLight, String careWater, String carePlacement,
                                  List<Photo> images, List<ShopSize> variants) {

    public record Photo(String imageUrl, String smallImageUrl, String altText) {}

    public record ShopSize(Long variantId, String sizeName, int priceCents, boolean soldOut) {}
}
