package com.flowershop.settings.controller;

import com.flowershop.image.ImageResponse;
import com.flowershop.settings.dto.SettingsImage;
import com.flowershop.settings.dto.SettingsRequest;
import com.flowershop.settings.dto.SettingsResponse;
import com.flowershop.settings.dto.SlotRequest;
import com.flowershop.settings.dto.SlotResponse;
import com.flowershop.settings.service.DeliverySlotService;
import com.flowershop.settings.service.ShopSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Tag(name = "Admin: settings")
@RestController
@RequestMapping("/api/admin")
public class AdminSettingsController {
    private final ShopSettingsService settings;
    private final DeliverySlotService slots;

    public AdminSettingsController(ShopSettingsService settings, DeliverySlotService slots) {
        this.settings = settings;
        this.slots = slots;
    }

    @Operation(summary = "Get the shop settings")
    @GetMapping("/settings")
    public SettingsResponse get() {
        return settings.get();
    }

    @Operation(summary = "Change the shop settings")
    @PutMapping("/settings")
    public SettingsResponse update(@Valid @RequestBody SettingsRequest req) {
        return settings.update(req);
    }

    @Operation(summary = "Change the logo or the top image", description = """
            The type is logo or hero. JPG, PNG or WebP, up to 5 MB. Codes: INVALID_IMAGE, IMAGE_TOO_LARGE,
            FILE_TOO_LARGE.""")
    @PostMapping(value = "/settings/images/{type}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageResponse changeImage(@PathVariable SettingsImage type, @RequestParam MultipartFile file) {
        return settings.changeImage(type, file);
    }

    @Operation(summary = "List all delivery times")
    @GetMapping("/delivery-slots")
    public List<SlotResponse> slots() {
        return slots.findAll();
    }

    @Operation(summary = "Add a delivery time", description = "Code: INVALID_TIME.")
    @PostMapping("/delivery-slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotResponse addSlot(@Valid @RequestBody SlotRequest req) {
        return slots.add(req);
    }

    @Operation(summary = "Change a delivery time", description = "Code: INVALID_TIME.")
    @PutMapping("/delivery-slots/{id}")
    public SlotResponse updateSlot(@PathVariable long id, @Valid @RequestBody SlotRequest req) {
        return slots.update(id, req);
    }
}
