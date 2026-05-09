package com.example.smart_ops_platform.Project_Management.controller.facade;

import com.example.smart_ops_platform.Project_Management.controller.dto.DashboardStatsDto;
import com.example.smart_ops_platform.Project_Management.service.facade.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDto> getGlobalStats() {
        return ResponseEntity.ok(dashboardService.getGlobalStats());
    }

    @GetMapping("/stats/manager/{managerId}")
    public ResponseEntity<DashboardStatsDto> getManagerStats(@PathVariable Long managerId) {
        return ResponseEntity.ok(dashboardService.getManagerStats(managerId));
    }

    @GetMapping("/stats/employee/{employeeId}")
    public ResponseEntity<DashboardStatsDto> getEmployeeStats(@PathVariable Long employeeId) {
        return ResponseEntity.ok(dashboardService.getEmployeeStats(employeeId));
    }
}
