package com.flowershop.order.entity;

import com.flowershop.audit.Audited;
import com.flowershop.checkout.dto.PlaceOrderRequest;
import com.flowershop.checkout.service.OrderTotals;
import com.flowershop.product.entity.ProductVariant;
import com.flowershop.settings.entity.DeliverySlot;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "orders")
public class Order extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long customerId;
    private Long deliverySlotId;
    private int orderNumber;
    private String trackingCode;
    private UUID checkoutKey;
    private String contactName;
    private String contactPhone;
    private String deliveryAddress;
    private LocalDate deliveryDate;
    private String slotLabel;
    private int subtotalCents;
    private int deliveryFeeCents;
    private int totalCents;
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.pending;
    private String cancelReason;
    private Integer cashReceivedCents;
    private Instant cashReceivedAt;
    private String cashNote;
    private Integer refundCents;
    private String refundReason;
    private Instant refundedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {}

    /** Copies the contact and delivery details, so later changes never alter an old order. */
    public Order(PlaceOrderRequest req, String phone, DeliverySlot slot, int orderNumber, String trackingCode) {
        this.checkoutKey = req.checkoutKey();
        this.contactName = req.name().strip();
        this.contactPhone = phone;
        this.deliveryAddress = req.address().strip();
        this.deliveryDate = req.deliveryDate();
        this.deliverySlotId = slot.getId();
        this.slotLabel = slot.label();
        this.orderNumber = orderNumber;
        this.trackingCode = trackingCode;
    }

    public void addItem(ProductVariant variant, int quantity) {
        items.add(new OrderItem(this, variant, quantity));
    }

    public void setTotals(OrderTotals totals) {
        subtotalCents = totals.subtotalCents();
        deliveryFeeCents = totals.deliveryFeeCents();
        totalCents = totals.totalCents();
    }

    public void setCustomer(long id) { customerId = id; }

    public void moveTo(OrderStatus next) { status = next; }

    public void receiveCash(int cents, String note) {
        cashReceivedCents = cents;
        cashReceivedAt = Instant.now();
        cashNote = note;
    }

    public void cancelBecause(String reason) { cancelReason = reason; }

    public void refund(int cents, String reason) {
        refundCents = cents;
        refundReason = reason;
        refundedAt = Instant.now();
    }

    /** Back to an earlier status. The cash and cancel details no longer apply. */
    public void reopen(OrderStatus earlier) {
        status = earlier;
        cancelReason = null;
        cashReceivedCents = null;
        cashReceivedAt = null;
        cashNote = null;
    }

    public boolean isRefunded() { return refundedAt != null; }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public int getOrderNumber() { return orderNumber; }
    public String getTrackingCode() { return trackingCode; }
    public String getContactName() { return contactName; }
    public String getContactPhone() { return contactPhone; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public String getSlotLabel() { return slotLabel; }
    public int getSubtotalCents() { return subtotalCents; }
    public int getDeliveryFeeCents() { return deliveryFeeCents; }
    public int getTotalCents() { return totalCents; }
    public OrderStatus getStatus() { return status; }
    public String getCancelReason() { return cancelReason; }
    public Integer getCashReceivedCents() { return cashReceivedCents; }
    public Instant getCashReceivedAt() { return cashReceivedAt; }
    public String getCashNote() { return cashNote; }
    public Integer getRefundCents() { return refundCents; }
    public String getRefundReason() { return refundReason; }
    public Instant getRefundedAt() { return refundedAt; }
    public List<OrderItem> getItems() { return items; }
}
