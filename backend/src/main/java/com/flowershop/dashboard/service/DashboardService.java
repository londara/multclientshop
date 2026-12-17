package com.flowershop.dashboard.service;

import com.flowershop.common.ShopTime;
import com.flowershop.dashboard.dto.DashboardResponse;
import com.flowershop.order.dto.OrderRowResponse;
import com.flowershop.order.entity.OrderStatus;
import com.flowershop.order.repository.OrderRepository;
import com.flowershop.product.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final OrderRepository orders;
    private final ProductVariantRepository variants;
    private final ShopTime time;

    public DashboardService(OrderRepository orders, ProductVariantRepository variants, ShopTime time) {
        this.orders = orders;
        this.variants = variants;
        this.time = time;
    }

    @Transactional(readOnly = true)
    public DashboardResponse get() {
        var month = time.startOfMonth();
        return new DashboardResponse(
                orders.countByCreatedAtGreaterThanEqualAndStatusNot(time.startOfToday(), OrderStatus.cancelled),
                orders.countByStatus(OrderStatus.pending),
                orders.cashReceivedSince(month) - orders.refundedSince(month),
                variants.countLowStock(),
                orders.findTop5ByOrderByIdDesc().stream().map(OrderRowResponse::of).toList());
    }
}
