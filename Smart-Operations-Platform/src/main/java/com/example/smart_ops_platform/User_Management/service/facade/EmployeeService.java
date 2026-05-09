package com.example.smart_ops_platform.User_Management.service.facade;

import java.util.List;

import com.example.smart_ops_platform.User_Management.bean.Employee;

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
    String getManagerId(String employeeId);
}
