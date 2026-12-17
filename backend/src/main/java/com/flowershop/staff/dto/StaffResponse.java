package com.flowershop.staff.dto;

import com.flowershop.audit.AuditResponse;
import com.flowershop.staff.entity.AdminUser;
import com.flowershop.staff.entity.RoleName;
import java.time.Instant;

public record StaffResponse(long id, String fullName, String email, RoleName role, boolean active,
                            Instant lastLoginAt, AuditResponse audit) {

    public static StaffResponse of(AdminUser u) {
        return new StaffResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().getName(), u.isActive(),
                u.getLastLoginAt(), AuditResponse.of(u));
    }
}
