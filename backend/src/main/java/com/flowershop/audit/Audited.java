package com.flowershop.audit;

import com.flowershop.staff.entity.AdminUser;
import jakarta.persistence.*;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import java.time.Instant;

/** For rows that can change. Spring fills in the fields on every save. */
@MappedSuperclass
public abstract class Audited extends Created {
    @LastModifiedDate
    private Instant updatedAt;

    @LastModifiedBy
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private AdminUser updatedBy;

    /** Use it when only a part changed, such as a product's price or photo. */
    public void markChanged() { updatedAt = Instant.now(); }

    public Instant getUpdatedAt() { return updatedAt; }
    public AdminUser getUpdatedBy() { return updatedBy; }
}
