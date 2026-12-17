package com.flowershop.settings.dto;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

public record SlotRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotNull Boolean active,
        Integer sortOrder) {

    public SlotRequest {
        if (sortOrder == null) sortOrder = 0;
    }
}
