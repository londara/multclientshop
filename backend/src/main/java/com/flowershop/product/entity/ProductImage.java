package com.flowershop.product.entity;

import com.flowershop.audit.Audited;
import jakarta.persistence.*;

@Entity
@Table(name = "product_images")
public class ProductImage extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;
    private String imagePath;
    private String altText;
    private int sortOrder;

    protected ProductImage() {}

    public ProductImage(Product product, String imagePath, String altText, int sortOrder) {
        this.product = product;
        this.imagePath = imagePath;
        this.altText = altText;
        this.sortOrder = sortOrder;
    }

    public void moveTo(int position) { sortOrder = position; }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public String getImagePath() { return imagePath; }
    public String getAltText() { return altText; }
    public int getSortOrder() { return sortOrder; }
}
