package com.flowershop.product.service;

import com.flowershop.audit.AuditResponse;
import com.flowershop.category.entity.Category;
import com.flowershop.category.repository.CategoryRepository;
import com.flowershop.common.ApiException;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.common.Texts;
import com.flowershop.image.ImageService;
import com.flowershop.product.dto.AdminProductResponse;
import com.flowershop.product.dto.AdminProductRowResponse;
import com.flowershop.product.dto.CreateProductRequest;
import com.flowershop.product.dto.ProductImageResponse;
import com.flowershop.product.dto.StockFilter;
import com.flowershop.product.dto.UpdateProductRequest;
import com.flowershop.product.entity.Product;
import com.flowershop.product.entity.ProductVariant;
import com.flowershop.product.repository.ProductRepository;
import com.flowershop.redis.ShopCache;
import com.flowershop.stock.entity.StockMovement;
import com.flowershop.stock.entity.StockReason;
import com.flowershop.stock.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Products for the admin. */
@Service
public class AdminProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final StockMovementRepository movements;
    private final ImageService images;
    private final ShopCache cache;

    public AdminProductService(ProductRepository products, CategoryRepository categories,
                               StockMovementRepository movements,
                               ImageService images, ShopCache cache) {
        this.products = products;
        this.categories = categories;
        this.movements = movements;
        this.images = images;
        this.cache = cache;
    }

    public PageResponse<AdminProductRowResponse> find(String text, Long categoryId, StockFilter stock, String shop,
                                                      PageQuery page) {
        String words = Texts.clean(text);
        String shopName = shop == null ? "" : shop.strip();
        var rows = products.findForAdmin(words == null ? "" : words, categoryId == null ? 0 : categoryId,
                stock == null ? "" : stock.name(), shopName, page.unsorted());
        return PageResponse.of(rows.map(r -> new AdminProductRowResponse(r.getId(), r.getName(), r.getShopName(), r.getCategoryName(),
                images.smallUrl(r.getImagePath()), r.getMinPrice(), r.getMaxPrice(), r.getStock(), r.getLowStock(),
                r.getVisible())));
    }

    @Transactional(readOnly = true)
    public List<String> shopNames() {
        return products.findShopNames();
    }

    @Transactional(readOnly = true)
    public AdminProductResponse findOne(long id) {
        return toResponse(findProduct(id));
    }

    @Transactional
    public AdminProductResponse add(CreateProductRequest req) {
        checkSizeNames(req.variants().stream().map(CreateProductRequest.NewSizeRequest::sizeName).toList());
        var product = new Product();
        product.update(req, findCategory(req.categoryId()));
        int position = 0;
        for (var size : req.variants()) {
            var variant = new ProductVariant(product, size.stockQty());
            variant.update(size.sizeName().strip(), size.priceCents(), size.lowStockLevel(), position++);
            product.getVariants().add(variant);
        }
        products.save(product);
        for (var v : product.getVariants()) {
            if (v.getStockQty() > 0)
                movements.save(new StockMovement(v.getId(), null, v.getStockQty(), StockReason.restock, "First stock"));
        }
        cache.clear();
        return toResponse(product);
    }

    /** Sizes that are not in the list are switched off. Stock is not changed here. */
    @Transactional
    public AdminProductResponse update(long id, UpdateProductRequest req) {
        checkSizeNames(req.variants().stream().map(UpdateProductRequest.ChangeSizeRequest::sizeName).toList());
        Product product = findProduct(id);
        product.update(req, findCategory(req.categoryId()));

        var kept = new HashSet<ProductVariant>();
        int position = 0;
        for (var size : req.variants()) {
            ProductVariant variant = findSize(product, size);
            variant.update(size.sizeName().strip(), size.priceCents(), size.lowStockLevel(), position++);
            kept.add(variant);
        }
        product.getVariants().stream().filter(v -> !kept.contains(v)).forEach(ProductVariant::switchOff);
        product.markChanged();  // also when only a size changed
        products.flush();       // new sizes get their id here
        cache.clear();
        return toResponse(product);
    }

    @Transactional
    public void changeVisibility(long id, boolean visible) {
        findProduct(id).changeVisibility(visible);
        cache.clear();
    }

    @Transactional
    public void delete(long id) {
        findProduct(id).delete();
        cache.clear();
    }

    /** Finds the size by id. A size that was switched off comes back if the same name is added again. */
    private static ProductVariant findSize(Product product, UpdateProductRequest.ChangeSizeRequest size) {
        if (size.id() != null) {
            return product.getVariants().stream().filter(v -> v.getId().equals(size.id())).findFirst()
                    .orElseThrow(() -> ApiException.badRequest("INVALID_SIZE", "មានទំហំមួយមិនមែនជារបស់ផលិតផលនេះទេ"));
        }
        return product.getVariants().stream()
                .filter(v -> !v.isActive() && v.getSizeName().equalsIgnoreCase(size.sizeName().strip()))
                .findFirst()
                .orElseGet(() -> {
                    var added = new ProductVariant(product, 0);
                    product.getVariants().add(added);
                    return added;
                });
    }

    private static void checkSizeNames(List<String> names) {
        var unique = new HashSet<String>();
        for (String name : names) {
            if (!unique.add(name.strip().toLowerCase()))
                throw ApiException.badRequest("DUPLICATE_SIZE", "មានទំហំពីរដែលមានឈ្មោះដូចគ្នា");
        }
    }

    private Product findProduct(long id) {
        return products.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> ApiException.notFound("ផលិតផល"));
    }

    private Category findCategory(long id) {
        return categories.findById(id)
                .orElseThrow(() -> ApiException.badRequest("INVALID_CATEGORY", "សូមជ្រើសរើសប្រភេទ"));
    }

    private AdminProductResponse toResponse(Product p) {
        var sizes = p.activeVariants().stream()
                .map(v -> new AdminProductResponse.AdminSize(v.getId(), v.getSizeName(), v.getPriceCents(),
                        v.getStockQty(), v.getLowStockLevel()))
                .toList();
        var photos = p.getImages().stream()
                .map(i -> new ProductImageResponse(i.getId(), images.url(i.getImagePath()),
                        images.smallUrl(i.getImagePath()), i.getAltText()))
                .toList();
        return new AdminProductResponse(p.getId(), p.getCategory().getId(), p.getName(),
                p.getShopName(), p.getShopPhone(), p.getDescription(),
                p.getUnitLabel(), p.getCareLight(), p.getCareWater(), p.getCarePlacement(),
                p.isVisible(), sizes, photos, AuditResponse.of(p));
    }
}
