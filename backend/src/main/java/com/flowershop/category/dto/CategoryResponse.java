package com.flowershop.category.dto;

import com.flowershop.audit.AuditResponse;

public record CategoryResponse(Long id, String name, String description, String imageUrl,
                               boolean active, int sortOrder, long productCount, AuditResponse audit) {}
