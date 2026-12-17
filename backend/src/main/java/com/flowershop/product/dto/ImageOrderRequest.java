package com.flowershop.product.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record ImageOrderRequest(@NotEmpty List<@NotNull Long> imageIds) {}
