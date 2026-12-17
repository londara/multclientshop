package com.flowershop.image;

import java.util.Locale;

/** The folders inside backend/uploads. */
public enum ImageFolder {
    BRANDING, CATEGORIES, PRODUCTS, ADMIN;

    public String folderName() { return name().toLowerCase(Locale.ROOT); }
}
