package com.flowershop.product.dto;

/** The fields that "add" and "edit" have in common. */
public interface ProductDetails {
    String name();
    String shopName();
    String shopPhone();
    String description();
    String unitLabel();
    String careLight();
    String careWater();
    String carePlacement();
    Boolean visible();
}
