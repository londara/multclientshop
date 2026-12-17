package com.flowershop.catalog.service;

import com.flowershop.catalog.dto.ProductCardResponse;
import com.flowershop.catalog.dto.ProductPageResponse;
import com.flowershop.common.ApiException;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.common.Texts;
import com.flowershop.image.ImageService;
import com.flowershop.product.dto.ProductSort;
import com.flowershop.product.entity.Product;
import com.flowershop.product.repository.ProductRepository;
import com.flowershop.product.repository.ProductSearch;
import com.flowershop.redis.ShopCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.type.TypeReference;

/** Products for customers. */
@Service
public class StoreProductService {
    private final ProductSearch search;
    private final ProductRepository products;
    private final ImageService images;
    private final ShopCache cache;
    private final TransactionTemplate transaction;

    public StoreProductService(ProductSearch search, ProductRepository products, ImageService images,
                               ShopCache cache, TransactionTemplate transaction) {
        this.search = search;
        this.products = products;
        this.images = images;
        this.cache = cache;
        this.transaction = transaction;
    }

    public PageResponse<ProductCardResponse> find(String text, Long categoryId, ProductSort sort, PageQuery page) {
        String words = Texts.clean(text);
        if (words != null) return load(words, categoryId, sort, page);      // every search is different, so no cache
        String key = "products:%s:%s:%d:%d".formatted(categoryId, sort, page.page(), page.size());
        return cache.get(key, new TypeReference<>() {}, () -> load(null, categoryId, sort, page));
    }

    public ProductPageResponse findOne(long id) {
        // The transaction starts only when Redis does not have the answer
        return cache.get("product:" + id, new TypeReference<>() {}, () -> transaction.execute(t -> loadOne(id)));
    }

    private PageResponse<ProductCardResponse> load(String words, Long categoryId, ProductSort sort, PageQuery page) {
        var result = search.forShop(words, categoryId, sort, page);
        var cards = result.rows().stream()
                .map(r -> new ProductCardResponse(r.id(), r.name(), r.unitLabel(), images.smallUrl(r.imagePath()),
                        r.minPrice(), r.minPrice() != r.maxPrice(), r.stock() == 0))
                .toList();
        return PageResponse.of(cards, page, result.total());
    }

    private ProductPageResponse loadOne(long id) {
        Product p = products.findById(id).filter(Product::isOnSale)
                .filter(x -> !x.activeVariants().isEmpty())
                .orElseThrow(() -> ApiException.notFound("ផលិតផល"));
        var photos = p.getImages().stream()
                .map(i -> new ProductPageResponse.Photo(images.url(i.getImagePath()),
                        images.smallUrl(i.getImagePath()), i.getAltText()))
                .toList();
        var sizes = p.activeVariants().stream()
                .map(v -> new ProductPageResponse.ShopSize(v.getId(), v.getSizeName(),
                        v.getPriceCents(), v.getStockQty() == 0))
                .toList();
        return new ProductPageResponse(p.getId(), p.getCategory().getId(), p.getCategory().getName(),
                p.getName(), p.getDescription(), p.getUnitLabel(),
                p.getCareLight(), p.getCareWater(), p.getCarePlacement(), photos, sizes);
    }
}
