package com.example.smart_ops_platform.LeaveManagement.service.facade;

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import java.util.List;

public interface LeaveRequestService {
    List<LeaveRequestDto> findAll();

    LeaveRequestDto findById(Long id);

    LeaveRequestDto create(LeaveRequestDto dto);

    LeaveRequestDto update(LeaveRequestDto dto);

    int deleteById(Long id);

    void deleteByUser(Long userId);
}
