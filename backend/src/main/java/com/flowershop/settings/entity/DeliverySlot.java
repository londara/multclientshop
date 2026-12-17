package com.flowershop.settings.entity;

import com.flowershop.audit.Audited;
import com.flowershop.settings.dto.SlotRequest;
import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "delivery_slots")
public class DeliverySlot extends Audited {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private LocalTime startTime;
    private LocalTime endTime;
    @Column(name = "is_active")
    private boolean active;
    private int sortOrder;

    public DeliverySlot() {}

    public void update(SlotRequest req) {
        name = req.name().strip();
        startTime = req.startTime();
        endTime = req.endTime();
        active = req.active();
        sortOrder = req.sortOrder();
    }

    /** A slot can be chosen until it starts. */
    public boolean isAvailable(LocalDate date, LocalDateTime now) {
        return active && date.atTime(startTime).isAfter(now);
    }

    /** Copied into each order, such as "Morning (08:00 - 11:00)". */
    public String label() { return name + " (" + startTime + " - " + endTime + ")"; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public boolean isActive() { return active; }
    public int getSortOrder() { return sortOrder; }
}
