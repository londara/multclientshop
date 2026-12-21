package com.flowershop.product.entity;

import com.flowershop.audit.Audited;
import com.flowershop.category.entity.Category;
import com.flowershop.common.Texts;
import com.flowershop.customer.service.PhoneNumber;
import com.flowershop.product.dto.ProductDetails;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Category category;
    private String name;
    private String shopName;
    private String shopPhone;
    private String description;
    private String unitLabel;
    private String careLight;
    private String careWater;
    private String carePlacement;
    @Column(name = "is_visible")
    private boolean visible;
    private Instant deletedAt;

    @OneToMany(mappedBy = "product", cascade = CascadeType.PERSIST)
    @OrderBy("sortOrder, id")
    private List<ProductVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    @OrderBy("sortOrder, id")
    private List<ProductImage> images = new ArrayList<>();

    public Product() {}

    public void update(ProductDetails req, Category newCategory) {
        category = newCategory;
        name = req.name().strip();
        shopName = req.shopName().strip();
        shopPhone = PhoneNumber.standardize(req.shopPhone());
        description = Texts.clean(req.description());
        unitLabel = Texts.clean(req.unitLabel());
        careLight = Texts.clean(req.careLight());
        careWater = Texts.clean(req.careWater());
        carePlacement = Texts.clean(req.carePlacement());
        visible = req.visible();
    }

    public void changeVisibility(boolean show) { visible = show; }

    /** The row stays, because old orders use it. */
    public void delete() {
        deletedAt = Instant.now();
        visible = false;
    }

    /** Customers can see it. It also needs at least one active size. */
    public boolean isOnSale() { return visible && deletedAt == null && category.isActive(); }

    public List<ProductVariant> activeVariants() {
        return variants.stream().filter(ProductVariant::isActive).toList();
    }

    public Long getId() { return id; }
    public Category getCategory() { return category; }
    public String getName() { return name; }
    public String getShopName() { return shopName; }
    public String getShopPhone() { return shopPhone; }
    public String getDescription() { return description; }
    public String getUnitLabel() { return unitLabel; }
    public String getCareLight() { return careLight; }
    public String getCareWater() { return careWater; }
    public String getCarePlacement() { return carePlacement; }
    public boolean isVisible() { return visible; }
    public List<ProductVariant> getVariants() { return variants; }
    public List<ProductImage> getImages() { return images; }
}
