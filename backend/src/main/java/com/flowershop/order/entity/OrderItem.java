package com.flowershop.order.entity;

import com.flowershop.product.entity.ProductVariant;
import jakarta.persistence.*;

/** The name, shop and price are copied, so old orders never change. */
@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;
    private Long variantId;
    private String productName;
    private String shopName;
    private String sizeName;
    private int unitPriceCents;
    private int quantity;
    private int lineTotalCents;

    protected OrderItem() {}

    OrderItem(Order order, ProductVariant variant, int quantity) {
        this.order = order;
        this.variantId = variant.getId();
        this.productName = variant.getProduct().getName();
        this.shopName = variant.getProduct().getShopName();
        this.sizeName = variant.getSizeName();
        this.unitPriceCents = variant.getPriceCents();
        this.quantity = quantity;
        this.lineTotalCents = Math.multiplyExact(variant.getPriceCents(), quantity);
    }

    public Long getVariantId() { return variantId; }
    public String getProductName() { return productName; }
    public String getShopName() { return shopName; }
    public String getSizeName() { return sizeName; }
    public int getUnitPriceCents() { return unitPriceCents; }
    public int getQuantity() { return quantity; }
    public int getLineTotalCents() { return lineTotalCents; }
}
