package com.flowershop.product.controller;

import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.product.dto.AdminProductResponse;
import com.flowershop.product.dto.AdminProductRowResponse;
import com.flowershop.product.dto.CreateProductRequest;
import com.flowershop.product.dto.ImageOrderRequest;
import com.flowershop.product.dto.ProductImageResponse;
import com.flowershop.product.dto.StockFilter;
import com.flowershop.product.dto.UpdateProductRequest;
import com.flowershop.product.dto.VisibilityRequest;
import com.flowershop.product.service.AdminProductService;
import com.flowershop.product.service.ProductImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Tag(name = "Admin: products")
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {
    private final AdminProductService products;
    private final ProductImageService photos;

    public AdminProductController(AdminProductService products, ProductImageService photos) {
        this.products = products;
        this.photos = photos;
    }

    @Operation(summary = "Find products", description = "Filter by name, category, stock (low or out), or shop name.")
    @GetMapping
    public PageResponse<AdminProductRowResponse> find(@RequestParam(required = false) String search,
                                                      @RequestParam(required = false) Long categoryId,
                                                      @RequestParam(required = false) StockFilter stock,
                                                      @RequestParam(required = false) String shop,
                                                      @ParameterObject PageQuery page) {
        return products.find(search, categoryId, stock, shop, page);
    }

    @Operation(summary = "Shop names", description = "Each shop name of the products once, A to Z, for the shop filter.")
    @GetMapping("/shops")
    public List<String> shopNames() {
        return products.shopNames();
    }

    @Operation(summary = "Get one product")
    @GetMapping("/{id}")
    public AdminProductResponse findOne(@PathVariable long id) {
        return products.findOne(id);
    }

    @Operation(summary = "Add a product", description = """
            Add its sizes, prices and first stock here. Add photos afterwards. Codes: INVALID_CATEGORY,
            DUPLICATE_SIZE.""")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminProductResponse add(@Valid @RequestBody CreateProductRequest req) {
        return products.add(req);
    }

    @Operation(summary = "Change a product", description = """
            Send every size you want to keep. Leave the id empty for a new size. Stock is changed in Admin:
            stock. Codes: INVALID_CATEGORY, INVALID_SIZE, DUPLICATE_SIZE.""")
    @PutMapping("/{id}")
    public AdminProductResponse update(@PathVariable long id, @Valid @RequestBody UpdateProductRequest req) {
        return products.update(id, req);
    }

    @Operation(summary = "Show or hide a product")
    @PatchMapping("/{id}/visibility")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeVisibility(@PathVariable long id, @Valid @RequestBody VisibilityRequest req) {
        products.changeVisibility(id, req.visible());
    }

    @Operation(summary = "Delete a product", description = """
            Hides it from the shop and the admin list. Old orders keep their details.""")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        products.delete(id);
    }

    @Operation(summary = "Add a photo", description = """
            The first photo is the main one. Code: TOO_MANY_IMAGES. JPG, PNG or WebP, up to 5 MB. Codes:
            INVALID_IMAGE, IMAGE_TOO_LARGE, FILE_TOO_LARGE.""")
    @PostMapping(value = "/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ProductImageResponse addImage(@PathVariable long id, @RequestParam MultipartFile file,
                                         @RequestParam(required = false) String altText) {
        return photos.add(id, file, altText);
    }

    @Operation(summary = "Change the order of the photos", description = """
            Send every photo id once. The first one becomes the main photo. Code: INVALID_IMAGES.""")
    @PutMapping("/{id}/images/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeImageOrder(@PathVariable long id, @Valid @RequestBody ImageOrderRequest req) {
        photos.changeOrder(id, req.imageIds());
    }

    @Operation(summary = "Delete a photo")
    @DeleteMapping("/{id}/images/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(@PathVariable long id, @PathVariable long imageId) {
        photos.delete(id, imageId);
    }
}
