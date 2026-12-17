package com.flowershop.customer.dto;

import com.flowershop.order.dto.OrderRowResponse;
import java.time.Instant;
import java.util.List;

/** The newest 100 orders of one customer. */
public record CustomerResponse(Long id, String fullName, String phone, String latestAddress,
                               Instant createdAt, Instant updatedAt, List<OrderRowResponse> orders) {}
