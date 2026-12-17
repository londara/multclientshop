package com.flowershop.product.entity;

import com.flowershop.audit.Audited;
import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;

/**
 * One size of a product. The price and stock belong to the size.
 * DynamicUpdate saves only the changed columns. Without it, editing a price could
 * overwrite the stock number while a customer is ordering.
 */
@Entity
@Table(name = "product_variants")
@DynamicUpdate
public class ProductVariant extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;
    private String sizeName;
    private int priceCents;             // $25.00 = 2500
    private int stockQty;               // change it only with ProductVariantRepository.changeStock
    private int lowStockLevel;
    @Column(name = "is_active")
    private boolean active = true;
    private int sortOrder;

    protected ProductVariant() {}

    public ProductVariant(Product product, int firstStock) {
        this.product = product;
        this.stockQty = firstStock;
    }

    public void update(String sizeName, int priceCents, int lowStockLevel, int sortOrder) {
        this.sizeName = sizeName;
        this.priceCents = priceCents;
        this.lowStockLevel = lowStockLevel;
        this.sortOrder = sortOrder;
        this.active = true;
    }

    /** The row stays, because old orders use it. */
    public void switchOff() { active = false; }

    public boolean isOnSale() { return active && product.isOnSale(); }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public String getSizeName() { return sizeName; }
    public int getPriceCents() { return priceCents; }
    public int getStockQty() { return stockQty; }
    public int getLowStockLevel() { return lowStockLevel; }
    public boolean isActive() { return active; }
}
