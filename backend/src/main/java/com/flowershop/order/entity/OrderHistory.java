package com.flowershop.order.entity;

import com.flowershop.audit.Created;
import jakarta.persistence.*;

@Entity
@Table(name = "order_history")
public class OrderHistory extends Created {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long orderId;
    @Enumerated(EnumType.STRING)
    private OrderStatus fromStatus;
    @Enumerated(EnumType.STRING)
    private OrderStatus toStatus;
    private String note;

    protected OrderHistory() {}

    public OrderHistory(Long orderId, OrderStatus from, OrderStatus to, String note) {
        this.orderId = orderId;
        this.fromStatus = from;
        this.toStatus = to;
        this.note = note;
    }

    public OrderStatus getFromStatus() { return fromStatus; }
    public OrderStatus getToStatus() { return toStatus; }
    public String getNote() { return note; }
}
