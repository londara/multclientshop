package com.flowershop.customer.controller;

import com.flowershop.common.PageQuery;
import com.flowershop.customer.dto.CustomerListResponse;
import com.flowershop.customer.dto.CustomerResponse;
import com.flowershop.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin: customers")
@RestController
@RequestMapping("/api/admin/customers")
public class AdminCustomerController {
    private final CustomerService customers;

    public AdminCustomerController(CustomerService customers) { this.customers = customers; }

    @Operation(summary = "Find customers", description = "Search by name or phone.")
    @GetMapping
    public CustomerListResponse find(@RequestParam(required = false) String search, @ParameterObject PageQuery page) {
        return customers.find(search, page);
    }

    @Operation(summary = "Get one customer", description = "With their orders.")
    @GetMapping("/{id}")
    public CustomerResponse findOne(@PathVariable long id) {
        return customers.findOne(id);
    }
}
