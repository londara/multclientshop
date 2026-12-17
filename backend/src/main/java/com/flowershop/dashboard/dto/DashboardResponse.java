package com.flowershop.dashboard.dto;

import com.flowershop.order.dto.OrderRowResponse;
import java.util.List;

public record DashboardResponse(long ordersToday, long waiting, long revenueThisMonthCents,
                                long lowStockCount, List<OrderRowResponse> latestOrders) {}
