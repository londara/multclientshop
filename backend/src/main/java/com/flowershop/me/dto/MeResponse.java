package com.flowershop.me.dto;

import com.flowershop.staff.entity.RoleName;

public record MeResponse(String fullName, String email, String avatarUrl, RoleName role) {}
