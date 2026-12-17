package com.flowershop.catalog.controller;

import com.flowershop.catalog.dto.ProductCardResponse;
import com.flowershop.catalog.dto.ProductPageResponse;
import com.flowershop.catalog.dto.StoreCategoryResponse;
import com.flowershop.catalog.service.StoreProductService;
import com.flowershop.category.service.CategoryService;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.product.dto.ProductSort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "Shop: products")
@RestController
@RequestMapping("/api/store")
public class StoreCatalogController {
    private final CategoryService categories;
    private final StoreProductService products;

    public StoreCatalogController(CategoryService categories, StoreProductService products) {
        this.categories = categories;
        this.products = products;
    }

    @Operation(summary = "List the categories")
    @GetMapping("/categories")
    public List<StoreCategoryResponse> categories() {
        return categories.findForShop();
    }

    @Operation(summary = "Find products", description = "Sort by newest, price or best-selling. Code: INVALID_SORT.")
    @GetMapping("/products")
    public PageResponse<ProductCardResponse> products(@RequestParam(required = false) String search,
                                                      @RequestParam(required = false) Long categoryId,
                                                      @RequestParam(defaultValue = "newest") String sort,
                                                      @ParameterObject PageQuery page) {
        return products.find(search, categoryId, ProductSort.of(sort), page);
    }

    @Operation(summary = "Get one product", description = "With its sizes and photos.")
    @GetMapping("/products/{id}")
    public ProductPageResponse product(@PathVariable long id) {
        return products.findOne(id);
    }
}
