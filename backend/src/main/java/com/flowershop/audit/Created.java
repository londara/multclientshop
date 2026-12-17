package com.flowershop.audit;

import com.flowershop.staff.entity.AdminUser;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;

/** For rows that never change, such as history. Spring fills in both fields when the row is saved. */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class Created {
    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    /** Empty when a customer or the system created the row. */
    @CreatedBy
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", updatable = false)
    private AdminUser createdBy;

    public Instant getCreatedAt() { return createdAt; }
    public AdminUser getCreatedBy() { return createdBy; }
}
