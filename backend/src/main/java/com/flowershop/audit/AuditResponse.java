package com.flowershop.audit;

import com.flowershop.staff.entity.AdminUser;
import java.time.Instant;

/** Who and when, for the admin pages only. Never send this to customers. */
public record AuditResponse(Instant createdAt, String createdBy, Instant updatedAt, String updatedBy) {

    public static AuditResponse of(Audited row) {
        return new AuditResponse(row.getCreatedAt(), nameOf(row.getCreatedBy()),
                row.getUpdatedAt(), nameOf(row.getUpdatedBy()));
    }

    /** Empty when there is no author. */
    public static String nameOf(AdminUser user) {
        return user == null ? null : user.getFullName();
    }
}
