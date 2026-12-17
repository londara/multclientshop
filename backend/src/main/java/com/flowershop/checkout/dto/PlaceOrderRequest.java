package com.flowershop.checkout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;

public record PlaceOrderRequest(
        @NotNull UUID checkoutKey,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 500) String address,
        @NotNull LocalDate deliveryDate,
        @NotNull Long deliverySlotId,
        @NotEmpty @Size(max = 50) List<@Valid @NotNull CartItemRequest> items,
        @NotNull Integer expectedTotalCents) {}
