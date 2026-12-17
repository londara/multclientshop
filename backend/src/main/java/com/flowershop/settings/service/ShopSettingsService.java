package com.flowershop.settings.service;

import com.flowershop.audit.AuditResponse;
import com.flowershop.image.ImageFolder;
import com.flowershop.image.ImageResponse;
import com.flowershop.image.ImageService;
import com.flowershop.redis.ShopCache;
import com.flowershop.settings.dto.SettingsImage;
import com.flowershop.settings.dto.SettingsRequest;
import com.flowershop.settings.dto.SettingsResponse;
import com.flowershop.settings.entity.ShopSettings;
import com.flowershop.settings.repository.ShopSettingsRepository;
import com.flowershop.shop.dto.ShopResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;

@Service
public class ShopSettingsService {
    private final ShopSettingsRepository settings;
    private final ImageService images;
    private final ShopCache cache;

    public ShopSettingsService(ShopSettingsRepository settings, ImageService images, ShopCache cache) {
        this.settings = settings;
        this.images = images;
        this.cache = cache;
    }

    /** For customers, from Redis when possible. */
    public ShopResponse getForShop() {
        return cache.get("shop", new TypeReference<>() {}, () -> toResponse(settings.get()));
    }

    /** For the admin, always from PostgreSQL. */
    @Transactional(readOnly = true)
    public SettingsResponse get() {
        return forAdmin(settings.get());
    }

    @Transactional
    public SettingsResponse update(SettingsRequest req) {
        ShopSettings shop = settings.get();
        shop.update(req);
        settings.flush();       // sets the change date and author
        cache.clear();
        return forAdmin(shop);
    }

    @Transactional
    public ImageResponse changeImage(SettingsImage type, MultipartFile file) {
        ShopSettings shop = settings.get();
        String oldPath = type == SettingsImage.logo ? shop.getLogoPath() : shop.getHeroImagePath();
        String newPath = images.save(file, ImageFolder.BRANDING);
        if (type == SettingsImage.logo) shop.changeLogo(newPath);
        else shop.changeHeroImage(newPath);
        images.deleteAfterCommit(oldPath);
        cache.clear();
        return new ImageResponse(images.url(newPath));
    }

    private SettingsResponse forAdmin(ShopSettings s) {
        return new SettingsResponse(toResponse(s), AuditResponse.of(s));
    }

    private ShopResponse toResponse(ShopSettings s) {
        return new ShopResponse(s.getShopName(), images.url(s.getLogoPath()), s.getThemePrimary(), s.getThemeAccent(),
                s.getHeroTitle(), s.getHeroText(), images.url(s.getHeroImagePath()),
                s.getPhone(), s.getEmail(), s.getAddress(), s.getOpeningHours(),
                s.getDeliveryFeeCents(), s.isFreeDeliveryOn(), s.getFreeDeliveryMinCents(),
                s.getFacebookUrl(), s.getTiktokUrl(), s.getInstagramUrl());
    }
}
