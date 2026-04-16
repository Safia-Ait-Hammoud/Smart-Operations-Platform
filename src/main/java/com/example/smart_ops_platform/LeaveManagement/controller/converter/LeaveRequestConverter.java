package com.example.smart_ops_platform.LeaveManagement.controller.converter;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;

public class LeaveRequestConverter {
    public static LeaveRequestDto toDto(LeaveRequest entity) {
        LeaveRequestDto dto = new LeaveRequestDto();
        dto.setId(entity.getId());
        dto.setType(entity.getType());
        dto.setStatus(entity.getStatus());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setReason(entity.getReason());
        dto.setManagerComment(entity.getManagerComment());
        dto.setHrComment(entity.getHrComment());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setEmployeeId(entity.getEmployee() != null ? entity.getEmployee().getUsername() : null);
        dto.setManagerId(entity.getManager() != null ? entity.getManager().getUsername() : null);
        return dto;
    }
    // Add fromDto if needed
}
