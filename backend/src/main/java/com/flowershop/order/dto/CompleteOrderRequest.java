package com.flowershop.order.dto;

import jakarta.validation.constraints.*;

public record CompleteOrderRequest(
        @NotNull @PositiveOrZero Integer cashReceivedCents,
        @Size(max = 500) String note) {}
