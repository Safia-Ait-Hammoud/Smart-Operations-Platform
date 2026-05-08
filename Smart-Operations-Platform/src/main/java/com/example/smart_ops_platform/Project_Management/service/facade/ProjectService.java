package com.example.smart_ops_platform.Project_Management.service.facade;

import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.bean_enums.ProjectStatus;
import java.util.List;

public interface ProjectService {
    List<Project> findAll();
    List<Project> findByManagerId(Long managerId);
    List<Project> findByEmployeeId(Long employeeId);
    Project findById(Long id);
    Project save(Project project);
    Project update(Project project);
    int deleteById(Long id);
    List<Project> findByStatus(ProjectStatus status);
    Integer getProgress(Long projectId);
    Integer getRemainingDays(Long projectId);
}
