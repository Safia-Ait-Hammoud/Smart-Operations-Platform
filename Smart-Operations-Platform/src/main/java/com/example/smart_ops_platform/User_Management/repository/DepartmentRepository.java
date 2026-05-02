package com.example.smart_ops_platform.User_Management.repository;

import com.example.smart_ops_platform.User_Management.bean.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Department findByName(String name);
}
