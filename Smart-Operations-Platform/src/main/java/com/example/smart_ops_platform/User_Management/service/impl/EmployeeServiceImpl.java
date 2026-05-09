package com.example.smart_ops_platform.User_Management.service.impl;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository repository;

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
    public String getManagerId(String employeeId) {
        return repository.getManagerId(employeeId);
    }
}
