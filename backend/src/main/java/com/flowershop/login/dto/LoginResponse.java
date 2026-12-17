package com.flowershop.login.dto;

import com.flowershop.staff.entity.RoleName;

/** Send the token with every admin request: "Authorization: Bearer (token)". */
public record LoginResponse(String token, String tokenType, long expiresInSeconds, RoleName role) {}
