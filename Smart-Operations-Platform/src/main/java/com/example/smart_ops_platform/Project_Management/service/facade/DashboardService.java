package com.example.smart_ops_platform.Project_Management.service.facade;

import com.example.smart_ops_platform.Project_Management.controller.dto.DashboardStatsDto;

public interface DashboardService {

    DashboardStatsDto getGlobalStats();

    DashboardStatsDto getManagerStats(Long managerId);

    DashboardStatsDto getEmployeeStats(Long employeeId);
}