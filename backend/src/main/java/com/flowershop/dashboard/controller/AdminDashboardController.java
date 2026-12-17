package com.flowershop.dashboard.controller;

import com.flowershop.dashboard.dto.DashboardResponse;
import com.flowershop.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Admin: dashboard")
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {
    private final DashboardService dashboard;

    public AdminDashboardController(DashboardService dashboard) { this.dashboard = dashboard; }

    @Operation(summary = "Get the dashboard numbers")
    @GetMapping
    public DashboardResponse get() {
        return dashboard.get();
    }
}
