package com.flowershop.order.dto;

import com.flowershop.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull OrderStatus status) {}
