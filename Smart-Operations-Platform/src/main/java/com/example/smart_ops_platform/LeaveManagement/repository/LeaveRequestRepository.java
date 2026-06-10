package com.example.smart_ops_platform.LeaveManagement.repository;

import java.time.LocalDate;
import java.util.List;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.bean_enums.LeaveStatus;
import com.example.smart_ops_platform.bean_enums.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    // Add custom queries if needed
    List<LeaveRequest> findByEmployee_Id(Long employeeId);
    List<LeaveRequest> findByManagerId(Long managerId);
    List<LeaveRequest> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status);

    List<LeaveRequest> findByEmployee_IdAndStartDateBetween(
            Long employeeId, LocalDate start, LocalDate end);

    List<LeaveRequest> findByEmployeeIdAndTypeAndStatus(
            Long employeeId, LeaveType type, LeaveStatus status);

    void deleteByEmployee(Employee employee);
    void deleteByManager(Employee manager);
    
}
