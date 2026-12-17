package com.flowershop.shop.dto;

public record ShopResponse(
        String shopName, String logoUrl, String themePrimary, String themeAccent,
        String heroTitle, String heroText, String heroImageUrl,
        String phone, String email, String address, String openingHours,
        int deliveryFeeCents, boolean freeDeliveryOn, int freeDeliveryMinCents,
        String facebookUrl, String tiktokUrl, String instagramUrl) {}
