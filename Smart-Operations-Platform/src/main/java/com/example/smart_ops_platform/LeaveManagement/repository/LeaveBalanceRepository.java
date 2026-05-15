package com.example.smart_ops_platform.LeaveManagement.repository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveBalance;
import com.example.smart_ops_platform.User_Management.bean.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    void deleteByEmployee(User employee);
}
