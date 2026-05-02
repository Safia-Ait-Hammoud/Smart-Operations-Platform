package com.example.smart_ops_platform.LeaveManagement.controller.converter;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveBalance;
import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveBalanceDto;

public class LeaveBalanceConverter {
    public static LeaveBalanceDto toDto(LeaveBalance entity) {
        LeaveBalanceDto dto = new LeaveBalanceDto();
        dto.setId(entity.getId());
        dto.setYear(entity.getYear());
        dto.setTotalAnnualDays(entity.getTotalAnnualDays());
        dto.setUsedDays(entity.getUsedDays());
        dto.setBalanceStartDays(entity.getBalanceStartDays());
        dto.setUsedSickDays(entity.getUsedSickDays());
        dto.setEmployeeId(entity.getEmployee() != null ? entity.getEmployee().getId() : null);
        return dto;
    }
}
