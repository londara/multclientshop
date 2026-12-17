package com.flowershop.checkout.service;

import com.flowershop.checkout.dto.CartRequest;
import com.flowershop.checkout.dto.CartResponse;
import com.flowershop.image.ImageService;
import com.flowershop.product.entity.ProductImage;
import com.flowershop.product.entity.ProductVariant;
import com.flowershop.product.repository.ProductImageRepository;
import com.flowershop.product.repository.ProductVariantRepository;
import com.flowershop.settings.repository.ShopSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

/** Shows the current prices for a cart. Nothing is saved, and no stock is held. */
@Service
public class CartService {
    private final ProductVariantRepository variants;
    private final ProductImageRepository photos;
    private final ShopSettingsRepository settings;
    private final ImageService images;

    public CartService(ProductVariantRepository variants, ProductImageRepository photos,
                       ShopSettingsRepository settings, ImageService images) {
        this.variants = variants;
        this.photos = photos;
        this.settings = settings;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public CartResponse check(CartRequest req) {
        var quantities = Quantities.of(req.items());
        var found = variants.findWithProduct(quantities.keySet()).stream()
                .collect(Collectors.toMap(ProductVariant::getId, v -> v));
        var mainPhotos = mainPhotos(found.values());

        long subtotal = 0;
        var items = new ArrayList<CartResponse.Item>();
        for (var entry : quantities.entrySet()) {
            ProductVariant v = found.get(entry.getKey());
            int quantity = entry.getValue();
            if (v == null) {
                items.add(CartResponse.Item.unknown(entry.getKey(), quantity));
                continue;
            }
            boolean available = v.isOnSale() && v.getStockQty() >= quantity;
            if (available) subtotal += (long) v.getPriceCents() * quantity;
            items.add(new CartResponse.Item(v.getId(), v.getProduct().getId(), v.getProduct().getName(),
                    v.getSizeName(), images.smallUrl(mainPhotos.get(v.getProduct().getId())),
                    v.getPriceCents(), quantity, available));
        }
        var totals = OrderTotals.of(subtotal, settings.get());
        return new CartResponse(items, totals.subtotalCents(), totals.deliveryFeeCents(), totals.totalCents());
    }

    private Map<Long, String> mainPhotos(Collection<ProductVariant> found) {
        var productIds = found.stream().map(v -> v.getProduct().getId()).collect(Collectors.toSet());
        var result = new HashMap<Long, String>();
        for (ProductImage photo : photos.findByProductIdInOrderBySortOrderAscIdAsc(productIds)) {
            result.putIfAbsent(photo.getProduct().getId(), photo.getImagePath());
        }
        return result;
    }
}
