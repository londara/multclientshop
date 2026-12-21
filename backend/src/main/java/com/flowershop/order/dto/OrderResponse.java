package com.flowershop.order.dto;

import com.flowershop.audit.AuditResponse;
import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderHistory;
import com.flowershop.order.entity.OrderStatus;
import java.time.*;
import java.util.List;

public record OrderResponse(
        Long id, int orderNumber, String trackingCode, OrderStatus status, Long customerId,
        String contactName, String contactPhone, String deliveryAddress, LocalDate deliveryDate, String deliveryTime,
        List<AdminOrderItemResponse> items, int subtotalCents, int deliveryFeeCents, int totalCents,
        String cancelReason, Integer cashReceivedCents, Instant cashReceivedAt, String cashNote,
        Integer refundCents, String refundReason, Instant refundedAt,
        Instant createdAt, List<History> history, AuditResponse audit) {

    public record History(OrderStatus from, OrderStatus to, String note, Instant at, String by) {}

    public static OrderResponse of(Order o, List<OrderHistory> history) {
        return new OrderResponse(o.getId(), o.getOrderNumber(), o.getTrackingCode(), o.getStatus(), o.getCustomerId(),
                o.getContactName(), o.getContactPhone(), o.getDeliveryAddress(), o.getDeliveryDate(), o.getSlotLabel(),
                o.getItems().stream().map(AdminOrderItemResponse::of).toList(),
                o.getSubtotalCents(), o.getDeliveryFeeCents(), o.getTotalCents(),
                o.getCancelReason(), o.getCashReceivedCents(), o.getCashReceivedAt(), o.getCashNote(),
                o.getRefundCents(), o.getRefundReason(), o.getRefundedAt(), o.getCreatedAt(),
                history.stream().map(h -> new History(h.getFromStatus(), h.getToStatus(), h.getNote(),
                        h.getCreatedAt(), AuditResponse.nameOf(h.getCreatedBy()))).toList(), AuditResponse.of(o));
    }
}
