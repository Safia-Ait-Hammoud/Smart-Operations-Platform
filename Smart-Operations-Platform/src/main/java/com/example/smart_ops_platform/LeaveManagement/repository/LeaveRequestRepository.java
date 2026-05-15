package com.example.smart_ops_platform.LeaveManagement.repository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import com.example.smart_ops_platform.User_Management.bean.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    void deleteByEmployee(User employee);
    void deleteByManager(User manager);
}
