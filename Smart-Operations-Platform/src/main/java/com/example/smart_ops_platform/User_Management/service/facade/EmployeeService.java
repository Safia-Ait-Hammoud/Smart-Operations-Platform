package com.example.smart_ops_platform.User_Management.service.facade;

import java.util.List;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;

public interface EmployeeService {
    List<Employee> findAll();

    Employee findById(Long id);

    Employee save(Employee employee);

    Employee update(Employee employee);

    int deleteById(Long id);

    Employee findByJobTitle(String jobTitle);
    // In EmployeeService.java
    List<Employee> findByDepartmentId(Long departmentId) ;
    List<Employee> findTeamByManagerId(Long managerId);
    Long getManagerId(Long employeeId);
    List<EmployeeDto> getManagedEmployees(Long managerId);
}