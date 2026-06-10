package com.example.smart_ops_platform.AI_Module.controller.converter;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.stereotype.Component;

@Component
public class ProductivityScoreConverter {

    public ProductivityScoreDTO toDto(ProductivityScore entity) {
        ProductivityScoreDTO dto = new ProductivityScoreDTO();

        dto.setId(entity.getId());
        dto.setEmployeeId(entity.getEmployee().getId());
        dto.setScore(entity.getScore());
        dto.setTasksCompleted(entity.getTasksCompleted());
        dto.setTasksAssigned(entity.getTasksAssigned());
        dto.setOnTimeDeliveryRate(entity.getOnTimeDeliveryRate());
        dto.setLeaveFrequency(entity.getLeaveFrequency());
        dto.setSickLeaveDays(entity.getSickLeaveDays());
        dto.setHoursRatio(entity.getHoursRatio());
        dto.setPeriodStart(entity.getPeriodStart());
        dto.setPeriodEnd(entity.getPeriodEnd());

        return dto;
    }

    public ProductivityScore toEntity(ProductivityScoreDTO dto, Employee employee) {
        ProductivityScore entity = new ProductivityScore();

        entity.setId(dto.getId());
        entity.setEmployee(employee);
        entity.setScore(dto.getScore());
        entity.setTasksCompleted(dto.getTasksCompleted());
        entity.setTasksAssigned(dto.getTasksAssigned());
        entity.setOnTimeDeliveryRate(dto.getOnTimeDeliveryRate());
        entity.setLeaveFrequency(dto.getLeaveFrequency());
        entity.setSickLeaveDays(dto.getSickLeaveDays());
        entity.setHoursRatio(dto.getHoursRatio());
        entity.setPeriodStart(dto.getPeriodStart());
        entity.setPeriodEnd(dto.getPeriodEnd());

        return entity;
    }
}