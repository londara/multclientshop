package com.flowershop.shop.controller;

import com.flowershop.settings.service.DeliverySlotService;
import com.flowershop.settings.service.ShopSettingsService;
import com.flowershop.shop.dto.AvailableSlotResponse;
import com.flowershop.shop.dto.ShopResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Shop: information")
@RestController
@RequestMapping("/api/store")
public class StoreShopController {
    private final ShopSettingsService settings;
    private final DeliverySlotService slots;

    public StoreShopController(ShopSettingsService settings, DeliverySlotService slots) {
        this.settings = settings;
        this.slots = slots;
    }

    @Operation(summary = "Get the shop information")
    @GetMapping("/shop")
    public ShopResponse shop() {
        return settings.getForShop();
    }

    @Operation(summary = "List the delivery times for a date", description = """
            The date looks like 2026-12-31. Code: DATE_IN_PAST.""")
    @GetMapping("/delivery-slots")
    public List<AvailableSlotResponse> deliverySlots(@RequestParam LocalDate date) {
        return slots.findAvailable(date);
    }
}
