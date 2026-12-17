package com.flowershop.customer.dto;

import java.time.Instant;

public record CustomerRowResponse(Long id, String fullName, String phone, String latestAddress, long orderCount,
                                  long totalSpentCents, boolean frequent, Instant createdAt) {}
