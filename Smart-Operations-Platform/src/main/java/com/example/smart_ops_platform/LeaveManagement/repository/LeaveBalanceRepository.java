package com.example.smart_ops_platform.LeaveManagement.repository;

import java.util.Optional;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveBalance;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    // Add custom queries if needed
    Optional<LeaveBalance> findByEmployeeId(String employeeId);
    void deleteByEmployee(User employee);
}
