package com.flowershop.category.entity;

import com.flowershop.audit.Audited;
import com.flowershop.category.dto.CategoryRequest;
import com.flowershop.common.Texts;
import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String imagePath;
    @Column(name = "is_active")
    private boolean active;
    private int sortOrder;

    public Category() {}

    public void update(CategoryRequest req) {
        name = req.name().strip();
        description = Texts.clean(req.description());
        active = req.active();
        sortOrder = req.sortOrder();
    }

    public void changeImage(String path) { imagePath = path; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public boolean isActive() { return active; }
    public int getSortOrder() { return sortOrder; }
}
