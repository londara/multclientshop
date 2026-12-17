package com.flowershop.checkout.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CartRequest(@NotEmpty @Size(max = 50) List<@Valid @NotNull CartItemRequest> items) {}
