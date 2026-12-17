package com.flowershop.settings.dto;

import com.flowershop.audit.AuditResponse;
import com.flowershop.shop.dto.ShopResponse;

/** For the admin: the same details that customers see, and who changed them. */
public record SettingsResponse(ShopResponse shop, AuditResponse audit) {}
