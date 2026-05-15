package com.example.smart_ops_platform.User_Management.service.impl;

import com.example.smart_ops_platform.User_Management.bean.Department;
import com.example.smart_ops_platform.User_Management.repository.DepartmentRepository;
import com.example.smart_ops_platform.User_Management.service.facade.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Autowired
    private DepartmentRepository repository;

    @Override
    public List<Department> findAll() {
        return repository.findAll();
    }

    @Override
    public Department findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Department save(Department department) {
        if (department.getName() == null || department.getName().isEmpty())
            throw new IllegalArgumentException("Department name is required");
        if (repository.findByName(department.getName()) != null)
            return null;
        return repository.save(department);
    }

    @Override
    public Department update(Department department) {
        if (repository.findById(department.getId()).orElse(null) == null)
            return null;
        return repository.save(department);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        Department department = repository.findById(id).orElse(null);
        if (department == null)
            return -1;

        // Vérifier s'il y a des employés
        if (department.getEmployees() != null && !department.getEmployees().isEmpty()) {
            return -2; // Code d'erreur spécifique pour "a des employés"
        }

        repository.deleteById(id);
        return 1;
    }

    @Override
    public Department findByName(String name) {
        return repository.findByName(name);
    }
}
