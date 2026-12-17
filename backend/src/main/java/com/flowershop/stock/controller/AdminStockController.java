package com.flowershop.stock.controller;

import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.stock.dto.StockMovementResponse;
import com.flowershop.stock.dto.StockRequest;
import com.flowershop.stock.dto.StockResponse;
import com.flowershop.stock.service.StockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin: stock")
@RestController
@RequestMapping("/api/admin/variants/{id}")
public class AdminStockController {
    private final StockService stock;

    public AdminStockController(StockService stock) { this.stock = stock; }

    @Operation(summary = "Change the stock of a size", description = """
            Use a plus number to add and a minus number to remove. The reason is restock or correction.
            Codes: OUT_OF_STOCK, INVALID_REASON, INVALID_QUANTITY.""")
    @PostMapping("/stock")
    public StockResponse change(@PathVariable long id, @Valid @RequestBody StockRequest req) {
        return stock.change(id, req);
    }

    @Operation(summary = "Get the stock history of a size")
    @GetMapping("/stock-movements")
    public PageResponse<StockMovementResponse> history(@PathVariable long id, @ParameterObject PageQuery page) {
        return stock.history(id, page);
    }
}
