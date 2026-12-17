package com.flowershop.product.dto;

import jakarta.validation.constraints.NotNull;

public record VisibilityRequest(@NotNull Boolean visible) {}
