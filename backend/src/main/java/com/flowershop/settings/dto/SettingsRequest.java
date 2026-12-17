package com.flowershop.settings.dto;

import jakarta.validation.constraints.*;

public record SettingsRequest(
        @NotBlank @Size(max = 100) String shopName,
        @Pattern(regexp = COLOR, message = "ត្រូវតែជាពណ៌ ដូចជា #283618") String themePrimary,
        @Pattern(regexp = COLOR, message = "ត្រូវតែជាពណ៌ ដូចជា #283618") String themeAccent,
        @Size(max = 200) String heroTitle,
        @Size(max = 500) String heroText,
        @Size(max = 50) String phone,
        @Size(max = 200) String email,
        @Size(max = 500) String address,
        @Size(max = 200) String openingHours,
        @NotNull @Min(0) @Max(1_000_000) Integer deliveryFeeCents,
        @NotNull Boolean freeDeliveryOn,
        @NotNull @Min(0) @Max(100_000_000) Integer freeDeliveryMinCents,
        @Size(max = 300) @Pattern(regexp = LINK, message = "ត្រូវតែចាប់ផ្តើមដោយ https://") String facebookUrl,
        @Size(max = 300) @Pattern(regexp = LINK, message = "ត្រូវតែចាប់ផ្តើមដោយ https://") String tiktokUrl,
        @Size(max = 300) @Pattern(regexp = LINK, message = "ត្រូវតែចាប់ផ្តើមដោយ https://") String instagramUrl) {

    private static final String COLOR = "^$|^#[0-9A-Fa-f]{6}$";
    private static final String LINK = "^$|^https://\\S+$";
}
