package com.flowershop.order.dto;

import com.flowershop.common.PageResponse;
import com.flowershop.order.entity.OrderStatus;
import java.util.Map;

/** statusCounts are for the filter buttons, and count all orders. */
public record OrderListResponse(PageResponse<OrderRowResponse> orders, Map<OrderStatus, Long> statusCounts) {}
