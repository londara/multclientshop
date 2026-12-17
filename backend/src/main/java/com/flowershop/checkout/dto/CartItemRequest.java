package com.flowershop.checkout.dto;

import jakarta.validation.constraints.*;

public record CartItemRequest(@NotNull Long variantId, @Min(1) @Max(99) int quantity) {}
