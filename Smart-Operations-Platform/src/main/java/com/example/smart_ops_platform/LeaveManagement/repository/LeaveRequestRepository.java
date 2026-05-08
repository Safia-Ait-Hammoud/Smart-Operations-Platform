package com.example.smart_ops_platform.LeaveManagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    // Add custom queries if needed
    List<LeaveRequest> findByEmployeeId(String employeeId);
    List<LeaveRequest> findByManagerId(String managerId);
    
}
