package com.flowershop.stock.entity;

import com.flowershop.audit.Created;
import jakarta.persistence.*;

@Entity
@Table(name = "stock_movements")
public class StockMovement extends Created {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long variantId;
    private Long orderId;
    private int changeQty;
    @Enumerated(EnumType.STRING)
    private StockReason reason;
    private String note;

    protected StockMovement() {}

    public StockMovement(Long variantId, Long orderId, int changeQty, StockReason reason, String note) {
        this.variantId = variantId;
        this.orderId = orderId;
        this.changeQty = changeQty;
        this.reason = reason;
        this.note = note;
    }
}
