package com.flowershop.order.dto;

import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderStatus;
import java.time.*;

public record OrderRowResponse(Long id, int orderNumber, String contactName, String contactPhone, int totalCents,
                               OrderStatus status, Integer cashReceivedCents, Integer refundCents,
                               LocalDate deliveryDate, String deliveryTime, Instant createdAt) {

    public static OrderRowResponse of(Order o) {
        return new OrderRowResponse(o.getId(), o.getOrderNumber(), o.getContactName(), o.getContactPhone(),
                o.getTotalCents(), o.getStatus(), o.getCashReceivedCents(), o.getRefundCents(),
                o.getDeliveryDate(), o.getSlotLabel(), o.getCreatedAt());
    }
}
