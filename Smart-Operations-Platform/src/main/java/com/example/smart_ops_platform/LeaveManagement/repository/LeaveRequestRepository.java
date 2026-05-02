package com.example.smart_ops_platform.LeaveManagement.repository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    // Add custom queries if needed
}
