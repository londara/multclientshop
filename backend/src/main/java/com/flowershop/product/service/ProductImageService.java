package com.flowershop.product.service;

import com.flowershop.common.ApiException;
import com.flowershop.common.Texts;
import com.flowershop.image.ImageFolder;
import com.flowershop.image.ImageService;
import com.flowershop.product.dto.ProductImageResponse;
import com.flowershop.product.entity.Product;
import com.flowershop.product.entity.ProductImage;
import com.flowershop.product.repository.ProductImageRepository;
import com.flowershop.product.repository.ProductRepository;
import com.flowershop.redis.ShopCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@Service
public class ProductImageService {
    private static final int MAX_PHOTOS = 10;

    private final ProductRepository products;
    private final ProductImageRepository photos;
    private final ImageService images;
    private final ShopCache cache;

    public ProductImageService(ProductRepository products, ProductImageRepository photos,
                               ImageService images, ShopCache cache) {
        this.products = products;
        this.photos = photos;
        this.images = images;
        this.cache = cache;
    }

    /** The new photo goes last. */
    @Transactional
    public ProductImageResponse add(long productId, MultipartFile file, String altText) {
        Product product = products.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> ApiException.notFound("ផលិតផល"));
        var existing = photos.findByProductIdOrderBySortOrderAscIdAsc(productId);
        if (existing.size() >= MAX_PHOTOS)
            throw ApiException.conflict("TOO_MANY_IMAGES", "ផលិតផលមួយអាចមានរូបភាពបានច្រើនបំផុត " + MAX_PHOTOS);
        int last = existing.isEmpty() ? 0 : existing.get(existing.size() - 1).getSortOrder() + 1;
        String path = images.save(file, ImageFolder.PRODUCTS);
        var photo = photos.save(new ProductImage(product, path, Texts.clean(altText), last));
        product.markChanged();
        cache.clear();
        return new ProductImageResponse(photo.getId(), images.url(path), images.smallUrl(path), photo.getAltText());
    }

    /** The first photo in the list becomes the main photo. */
    @Transactional
    public void changeOrder(long productId, List<Long> imageIds) {
        var existing = photos.findByProductIdOrderBySortOrderAscIdAsc(productId);
        var existingIds = new HashSet<>(existing.stream().map(ProductImage::getId).toList());
        if (imageIds.size() != existing.size() || !existingIds.equals(new HashSet<>(imageIds)))
            throw ApiException.badRequest("INVALID_IMAGES", "សូមផ្ញើរូបភាពនីមួយៗរបស់ផលិតផលនេះតែម្តងឱ្យគ្រប់");
        existing.forEach(photo -> photo.moveTo(imageIds.indexOf(photo.getId())));
        existing.get(0).getProduct().markChanged();
        cache.clear();
    }

    @Transactional
    public void delete(long productId, long imageId) {
        ProductImage photo = photos.findByIdAndProductId(imageId, productId)
                .orElseThrow(() -> ApiException.notFound("រូបភាព"));
        photo.getProduct().markChanged();
        photos.delete(photo);
        images.deleteAfterCommit(photo.getImagePath());
        cache.clear();
    }
}
