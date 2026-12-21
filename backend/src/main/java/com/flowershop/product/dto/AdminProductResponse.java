package com.flowershop.product.dto;

import com.flowershop.audit.AuditResponse;
import java.util.List;

public record AdminProductResponse(Long id, Long categoryId, String name, String shopName, String shopPhone,
                                   String description, String unitLabel,
                                   String careLight, String careWater, String carePlacement, boolean visible,
                                   List<AdminSize> variants, List<ProductImageResponse> images,
                                   AuditResponse audit) {

    public record AdminSize(Long id, String sizeName, int priceCents, int stockQty, int lowStockLevel) {}
}
