package com.flowershop.stock.dto;

import com.flowershop.stock.entity.StockReason;
import jakarta.validation.constraints.*;

public record StockRequest(
        @NotNull @Min(-1_000_000) @Max(1_000_000) Integer changeQty,
        @NotNull StockReason reason,
        @Size(max = 500) String note) {}
