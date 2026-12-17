package com.flowershop.order.dto;

import jakarta.validation.constraints.*;

public record RefundRequest(@NotNull @Positive Integer amountCents, @Size(max = 500) String reason) {}
