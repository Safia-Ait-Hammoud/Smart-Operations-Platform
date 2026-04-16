package com.example.smart_ops_platform.LeaveManagement.service.facade;

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import java.util.List;

public interface LeaveRequestService {
    List<LeaveRequestDto> findAll();
    LeaveRequestDto create(LeaveRequestDto dto);
    // Add more service methods as needed
}
