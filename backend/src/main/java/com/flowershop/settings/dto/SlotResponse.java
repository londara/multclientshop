package com.flowershop.settings.dto;

import com.flowershop.audit.AuditResponse;
import com.flowershop.settings.entity.DeliverySlot;
import java.time.LocalTime;

public record SlotResponse(Long id, String name, LocalTime startTime, LocalTime endTime,
                           boolean active, int sortOrder, AuditResponse audit) {

    public static SlotResponse of(DeliverySlot s) {
        return new SlotResponse(s.getId(), s.getName(), s.getStartTime(), s.getEndTime(),
                s.isActive(), s.getSortOrder(), AuditResponse.of(s));
    }
}
