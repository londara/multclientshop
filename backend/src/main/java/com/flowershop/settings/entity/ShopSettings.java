package com.flowershop.settings.entity;

import com.flowershop.audit.Audited;
import com.flowershop.settings.dto.SettingsRequest;
import jakarta.persistence.*;
import static com.flowershop.common.Texts.clean;

/** The settings of the one shop. The table always has exactly one row. */
@Entity
@Table(name = "shop_settings")
public class ShopSettings extends Audited {
    @Id
    private Short id = 1;
    private String shopName;
    private String logoPath;
    private String themePrimary;
    private String themeAccent;
    private String heroTitle;
    private String heroText;
    private String heroImagePath;
    private String phone;
    private String email;
    private String address;
    private String openingHours;
    private int deliveryFeeCents;
    private boolean freeDeliveryOn;
    private int freeDeliveryMinCents;
    private String facebookUrl;
    private String tiktokUrl;
    private String instagramUrl;

    protected ShopSettings() {}

    public void update(SettingsRequest req) {
        shopName = req.shopName().strip();
        themePrimary = clean(req.themePrimary());
        themeAccent = clean(req.themeAccent());
        heroTitle = clean(req.heroTitle());
        heroText = clean(req.heroText());
        phone = clean(req.phone());
        email = clean(req.email());
        address = clean(req.address());
        openingHours = clean(req.openingHours());
        deliveryFeeCents = req.deliveryFeeCents();
        freeDeliveryOn = req.freeDeliveryOn();
        freeDeliveryMinCents = req.freeDeliveryMinCents();
        facebookUrl = clean(req.facebookUrl());
        tiktokUrl = clean(req.tiktokUrl());
        instagramUrl = clean(req.instagramUrl());
    }

    public void changeLogo(String path) { logoPath = path; }
    public void changeHeroImage(String path) { heroImagePath = path; }

    public int deliveryFeeFor(long subtotalCents) {
        return freeDeliveryOn && subtotalCents >= freeDeliveryMinCents ? 0 : deliveryFeeCents;
    }

    public String getShopName() { return shopName; }
    public String getLogoPath() { return logoPath; }
    public String getThemePrimary() { return themePrimary; }
    public String getThemeAccent() { return themeAccent; }
    public String getHeroTitle() { return heroTitle; }
    public String getHeroText() { return heroText; }
    public String getHeroImagePath() { return heroImagePath; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getOpeningHours() { return openingHours; }
    public int getDeliveryFeeCents() { return deliveryFeeCents; }
    public boolean isFreeDeliveryOn() { return freeDeliveryOn; }
    public int getFreeDeliveryMinCents() { return freeDeliveryMinCents; }
    public String getFacebookUrl() { return facebookUrl; }
    public String getTiktokUrl() { return tiktokUrl; }
    public String getInstagramUrl() { return instagramUrl; }
}
