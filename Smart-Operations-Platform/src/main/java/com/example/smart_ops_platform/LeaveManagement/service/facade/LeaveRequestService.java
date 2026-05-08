package com.example.smart_ops_platform.LeaveManagement.service.facade;

import java.util.List;

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;

public interface LeaveRequestService {
    List<LeaveRequestDto> findAll();


    LeaveRequestDto create(LeaveRequestDto dto);

    LeaveRequestDto update(LeaveRequestDto dto);

    int deleteById(Long id);
    List<LeaveRequestDto> findByEmployeeId(String employeeId);
    List<LeaveRequestDto> getLeavesByManager(String managerId);
    void approveLeave(Long id);
    void rejectLeave(Long id);
    void addManagerComment(Long id, String comment);
    List<LeaveRequestDto> getManagerApprovedLeaves();
    void approveHR(Long id);
    void rejectHR(Long id);
    void addHRComment(Long id, String comment);
    List<LeaveRequestDto> findByStatusIn(List<String> statuses);
}
