package com.example.smart_ops_platform.LeaveManagement.service.facade;

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveBalanceDto;
import java.util.List;

public interface LeaveBalanceService {
    List<LeaveBalanceDto> findAll();

    LeaveBalanceDto findById(Long id);

    LeaveBalanceDto create(LeaveBalanceDto dto);

    LeaveBalanceDto update(LeaveBalanceDto dto);

    int deleteById(Long id);

    void deleteByUser(Long userId);
}
