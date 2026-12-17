package com.flowershop.category.controller;

import com.flowershop.category.dto.CategoryRequest;
import com.flowershop.category.dto.CategoryResponse;
import com.flowershop.category.service.CategoryService;
import com.flowershop.image.ImageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Tag(name = "Admin: categories")
@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {
    private final CategoryService categories;

    public AdminCategoryController(CategoryService categories) { this.categories = categories; }

    @Operation(summary = "List all categories")
    @GetMapping
    public List<CategoryResponse> findAll() {
        return categories.findForAdmin();
    }

    @Operation(summary = "Add a category", description = "Code: NAME_USED.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse add(@Valid @RequestBody CategoryRequest req) {
        return categories.add(req);
    }

    @Operation(summary = "Change a category", description = "Code: NAME_USED.")
    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable long id, @Valid @RequestBody CategoryRequest req) {
        return categories.update(id, req);
    }

    @Operation(summary = "Change the category image", description = """
            JPG, PNG or WebP, up to 5 MB. Codes: INVALID_IMAGE, IMAGE_TOO_LARGE, FILE_TOO_LARGE.""")
    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageResponse changeImage(@PathVariable long id, @RequestParam MultipartFile file) {
        return categories.changeImage(id, file);
    }

    @Operation(summary = "Delete a category", description = "Only when no product uses it. Code: CATEGORY_IN_USE.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        categories.delete(id);
    }
}
