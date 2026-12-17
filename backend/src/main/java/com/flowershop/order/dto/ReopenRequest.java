package com.flowershop.order.dto;

import jakarta.validation.constraints.Size;

public record ReopenRequest(@Size(max = 500) String reason) {}
