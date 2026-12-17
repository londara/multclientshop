package com.flowershop.stock.dto;

import com.flowershop.stock.entity.StockReason;
import java.time.Instant;

public record StockMovementResponse(Long id, int changeQty, StockReason reason, String note,
                                    Integer orderNumber, Instant createdAt, String createdBy) {}
