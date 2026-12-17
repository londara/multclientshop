package com.flowershop.order.dto;

import jakarta.validation.constraints.*;

/** returnStock is used only when the order was already out for delivery. */
public record CancelOrderRequest(@Size(max = 500) String reason, @NotNull Boolean returnStock) {}
