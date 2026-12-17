package com.flowershop.common;

import org.springframework.stereotype.Component;
import java.time.*;

/** "Today" and "this month" in the shop's own time zone. */
@Component
public class ShopTime {
    private final Clock clock;

    public ShopTime(Clock clock) { this.clock = clock; }

    public LocalDateTime now() { return LocalDateTime.now(clock); }

    public LocalDate today() { return LocalDate.now(clock); }

    public Instant startOf(LocalDate day) { return day.atStartOfDay(clock.getZone()).toInstant(); }

    public Instant startOfToday() { return startOf(today()); }

    public Instant startOfMonth() { return startOf(today().withDayOfMonth(1)); }
}
