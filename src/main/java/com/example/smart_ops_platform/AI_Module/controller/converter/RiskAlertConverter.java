package com.example.smart_ops_platform.AI_Module.controller.converter;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.AI_Module.controller.dto.RiskAlertDTO;
import com.example.smart_ops_platform.AI_Module.bean.Employee;
import org.springframework.stereotype.Component;

@Component
public class RiskAlertConverter {

    public RiskAlertDTO toDto(RiskAlert entity) {
        RiskAlertDTO dto = new RiskAlertDTO();

        dto.setId(entity.getId());
        dto.setEmployeeId(entity.getEmployee().getId());
        dto.setRiskLevel(entity.getRiskLevel().name());
        dto.setRiskType(entity.getRiskType());
        dto.setDescription(entity.getDescription());
        dto.setIsResolved(entity.getResolved());
        dto.setCreatedAt(entity.getCreatedAt());

        return dto;
    }

    public RiskAlert toEntity(RiskAlertDTO dto, Employee employee) {
        RiskAlert entity = new RiskAlert();

        entity.setId(dto.getId());
        entity.setEmployee(employee);
        entity.setRiskLevel(RiskLevel.valueOf(dto.getRiskLevel()));
        entity.setRiskType(dto.getRiskType());
        entity.setDescription(dto.getDescription());
        entity.setResolved(dto.getIsResolved());

        return entity;
    }
}