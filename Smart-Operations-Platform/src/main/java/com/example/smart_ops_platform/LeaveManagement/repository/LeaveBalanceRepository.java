package com.example.smart_ops_platform.LeaveManagement.repository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    // Add custom queries if needed
}
