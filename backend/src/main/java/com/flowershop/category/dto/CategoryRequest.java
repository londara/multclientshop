package com.flowershop.category.dto;

import jakarta.validation.constraints.*;

public record CategoryRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description,
        @NotNull Boolean active,
        Integer sortOrder) {

    public CategoryRequest {
        if (sortOrder == null) sortOrder = 0;
    }
}
