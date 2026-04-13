package com.example.smart_ops_platform.User_Management.repository;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Employee findByJobTitle(String jobTitle);
}
