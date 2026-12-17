package com.flowershop.shop.dto;

import java.time.LocalTime;

public record AvailableSlotResponse(Long id, String name, LocalTime startTime, LocalTime endTime) {}
