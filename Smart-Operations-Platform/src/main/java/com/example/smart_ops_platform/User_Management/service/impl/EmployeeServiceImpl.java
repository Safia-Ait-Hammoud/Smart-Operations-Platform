package com.example.smart_ops_platform.User_Management.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.example.smart_ops_platform.User_Management.controller.converter.EmployeeConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository repository;
    @Autowired
    private EmployeeConverter employeeConverter;

    @Override
    public List<Employee> findAll() {
        return repository.findAll();
    }

    @Override
    public Employee findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Employee save(Employee employee) {
        return repository.save(employee);
    }

    @Override
    public Employee update(Employee employee) {
        if (repository.findById(employee.getId()).orElse(null) == null)
            return null;
        return repository.save(employee);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).orElse(null) == null)
            return -1;
        repository.deleteById(id);
        return 1;
    }
    @Override
    public List<Employee> findByDepartmentId(Long departmentId) {
        return repository.findByDepartmentId(departmentId);
    }
    @Override
    public Employee findByJobTitle(String jobTitle) {
        return repository.findByJobTitle(jobTitle);
    }

    @Override
    public List<Employee> findTeamByManagerId(Long managerId) {
        return repository.findTeamByManagerId(managerId);
    }

    @Override
    public Long getManagerId(Long employeeId) {
        Employee employee = repository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getManager() == null) {
            return null;
        }
        return employee.getManager().getId();
    }

    @Override
    public List<EmployeeDto> getManagedEmployees(Long managerId) {
        List<Employee> employees = repository.findByManagerId(managerId);
        return employeeConverter.toDtos(employees);
    }


}