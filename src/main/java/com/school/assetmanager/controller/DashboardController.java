package com.school.assetmanager.controller;

import com.school.assetmanager.dto.response.DashboardResponseDTO;
import com.school.assetmanager.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Indicadores consolidados do inventário e dos empréstimos.")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Obtém indicadores gerais")
    public DashboardResponseDTO getDashboard() {
        return dashboardService.getDashboard();
    }
}
