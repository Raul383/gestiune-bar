package com.restaurant.app.controller;

import com.restaurant.app.dto.dashboard.DateDashboard;
import com.restaurant.app.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DateDashboard getDashboard() {
        return dashboardService.getDashboard();
    }
}
