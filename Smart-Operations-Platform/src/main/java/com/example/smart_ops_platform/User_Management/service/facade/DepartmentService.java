package com.example.smart_ops_platform.User_Management.service.facade;

import com.example.smart_ops_platform.User_Management.bean.Department;
import java.util.List;

public interface DepartmentService {
    List<Department> findAll();

    Department findById(Long id);

    Department save(Department department);

    Department update(Department department);

    int deleteById(Long id);

    Department findByName(String name);
}
