package com.flowershop.checkout.dto;

import jakarta.validation.constraints.*;

/** Search the orders by phone, or by order number. Give one of the two. */
public record OrderHistoryRequest(
        @Size(max = 30) String phone,
        @Min(1) @Max(999_999_999) Integer orderNumber) {}
