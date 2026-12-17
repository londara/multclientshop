package com.flowershop.category.service;

import com.flowershop.audit.AuditResponse;
import com.flowershop.catalog.dto.StoreCategoryResponse;
import com.flowershop.category.dto.CategoryRequest;
import com.flowershop.category.dto.CategoryResponse;
import com.flowershop.category.entity.Category;
import com.flowershop.category.repository.CategoryRepository;
import com.flowershop.common.ApiException;
import com.flowershop.image.ImageFolder;
import com.flowershop.image.ImageResponse;
import com.flowershop.image.ImageService;
import com.flowershop.product.repository.ProductRepository;
import com.flowershop.redis.ShopCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ImageService images;
    private final ShopCache cache;

    public CategoryService(CategoryRepository categories, ProductRepository products,
                           ImageService images, ShopCache cache) {
        this.categories = categories;
        this.products = products;
        this.images = images;
        this.cache = cache;
    }

    /** For customers, from Redis when possible. */
    public List<StoreCategoryResponse> findForShop() {
        return cache.get("categories", new TypeReference<>() {}, () ->
                categories.findForShop().stream()
                        .map(c -> new StoreCategoryResponse(c.category().getId(), c.category().getName(),
                                images.smallUrl(c.category().getImagePath()), c.productCount()))
                        .toList());
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findForAdmin() {
        return categories.findForAdmin().stream()
                .map(c -> toResponse(c.category(), c.productCount())).toList();
    }

    @Transactional
    public CategoryResponse add(CategoryRequest req) {
        if (categories.existsByNameIgnoreCase(req.name().strip())) throw nameUsed();
        var category = new Category();
        category.update(req);
        categories.save(category);
        cache.clear();
        return toResponse(category, 0);
    }

    @Transactional
    public CategoryResponse update(long id, CategoryRequest req) {
        Category category = find(id);
        if (categories.existsByNameIgnoreCaseAndIdNot(req.name().strip(), id)) throw nameUsed();
        category.update(req);
        categories.flush();     // sets the change date and author
        cache.clear();
        return toResponse(category, products.countByCategoryIdAndDeletedAtIsNull(id));
    }

    @Transactional
    public ImageResponse changeImage(long id, MultipartFile file) {
        Category category = find(id);
        String oldPath = category.getImagePath();
        String newPath = images.save(file, ImageFolder.CATEGORIES);
        category.changeImage(newPath);
        images.deleteAfterCommit(oldPath);
        cache.clear();
        return new ImageResponse(images.url(newPath));
    }

    @Transactional
    public void delete(long id) {
        Category category = find(id);
        if (products.existsByCategoryId(id))       // also counts deleted products, because the rows still exist
            throw ApiException.conflict("CATEGORY_IN_USE", "សូមប្តូរផលិតផលទៅប្រភេទផ្សេងជាមុនសិន ឬបិទប្រភេទនេះ");
        categories.delete(category);
        images.deleteAfterCommit(category.getImagePath());
        cache.clear();
    }

    private Category find(long id) {
        return categories.findById(id).orElseThrow(() -> ApiException.notFound("ប្រភេទ"));
    }

    private CategoryResponse toResponse(Category c, long productCount) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription(),
                images.url(c.getImagePath()), c.isActive(), c.getSortOrder(), productCount, AuditResponse.of(c));
    }

    private static ApiException nameUsed() {
        return ApiException.conflict("NAME_USED", "ឈ្មោះប្រភេទនេះមានរួចហើយ");
    }
}
