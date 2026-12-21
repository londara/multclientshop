package com.flowershop.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateProductRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 100) String shopName,
        @NotBlank @Size(max = 30) String shopPhone,
        @NotNull Long categoryId,
        @Size(max = 5000) String description,
        @Size(max = 50) String unitLabel,
        @Size(max = 500) String careLight,
        @Size(max = 500) String careWater,
        @Size(max = 500) String carePlacement,
        @NotNull Boolean visible,
        @NotEmpty @Size(max = 20) List<@Valid @NotNull NewSizeRequest> variants) implements ProductDetails {

    public record NewSizeRequest(
            @NotBlank @Size(max = 50) String sizeName,
            @NotNull @Min(0) @Max(10_000_000) Integer priceCents,
            @NotNull @Min(0) @Max(1_000_000) Integer stockQty,
            @NotNull @Min(0) @Max(1_000_000) Integer lowStockLevel) {}
}
