package com.flowershop.settings.repository;

import com.flowershop.settings.entity.ShopSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopSettingsRepository extends JpaRepository<ShopSettings, Short> {

    /** The one row, created by Flyway. */
    default ShopSettings get() { return findById((short) 1).orElseThrow(); }
}
