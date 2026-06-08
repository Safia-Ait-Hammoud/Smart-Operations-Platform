package com.example.smart_ops_platform.AI_Module.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.AI_Module.controller.dto.RiskAlertDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.RiskAlertService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WeeklyRiskAnalysisService {

    private final EmployeeRepository employeeRepository = null;
    private final RiskAlertService riskAlertService = null;
    
    // ⏰ Every Sunday at 23:00
    @Scheduled(cron = "0 0 23 ? * SUN")
    public void runWeeklyAnalysis() {

        List<Employee> employees = employeeRepository.findAll();

        for (Employee employee : employees) {

            // 1️⃣ Build ML input DTO
            RiskAlertDTO dto = new RiskAlertDTO();
            dto.setEmployeeId(employee.getId());

            // TEMP FAKE DATA (replace later with analytics)
            dto.setRiskType("AI_DETECTED");
            dto.setDescription("Weekly AI burnout analysis");

            // 👇 Call FastAPI model
            RiskAlertDTO prediction = riskAlertService.predictRisk(dto);

            // 2️⃣ If model says notify HR → create alert
            if (prediction.getNotifyHr() != null && prediction.getNotifyHr()) {

                RiskAlert alert = new RiskAlert();
                alert.setEmployee(employee);
                alert.setRiskLevel(prediction.getRiskLevel());
                alert.setRiskType("AI_DETECTED");
                alert.setDescription("AI detected burnout risk");
                alert.setCreatedAt(LocalDateTime.now());

                riskAlertService.save(alert);
            }
        }

        System.out.println("✅ Weekly AI Risk Analysis completed");
    }
}