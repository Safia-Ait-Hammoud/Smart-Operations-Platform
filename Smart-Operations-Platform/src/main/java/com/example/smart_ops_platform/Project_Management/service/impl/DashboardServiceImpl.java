package com.example.smart_ops_platform.Project_Management.service.impl;

import com.example.smart_ops_platform.Project_Management.controller.dto.DashboardStatsDto;
import com.example.smart_ops_platform.Project_Management.repository.ProjectRepository;
import com.example.smart_ops_platform.Project_Management.repository.TaskRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.DashboardService;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import org.springframework.stereotype.Service;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public DashboardServiceImpl(
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository
    ) {
        this.projectRepository   = projectRepository;
        this.taskRepository     = taskRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public DashboardStatsDto getGlobalStats() {
        long total      = taskRepository.count();
        long completed  = taskRepository.countByStatus(TaskStatus.DONE);
        long pending    = taskRepository.countByStatus(TaskStatus.TODO);
        long inProgress = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);

        return new DashboardStatsDto(
                projectRepository.count(),
                total,
                completed,
                pending,
                inProgress,
                employeeRepository.count(),
                total > 0 ? (completed * 100.0 / total) : 0
        );
    }

    @Override
    public DashboardStatsDto getManagerStats(Long managerId) {
        long total      = taskRepository.countByProjectManagerId(managerId);
        long completed  = taskRepository.countByProjectManagerIdAndStatus(managerId, TaskStatus.DONE);
        long pending    = taskRepository.countByProjectManagerIdAndStatus(managerId, TaskStatus.TODO);
        long inProgress = taskRepository.countByProjectManagerIdAndStatus(managerId, TaskStatus.IN_PROGRESS);

        return new DashboardStatsDto(
                projectRepository.countByManagerId(managerId),
                total,
                completed,
                pending,
                inProgress,
                employeeRepository.countByManagerId(managerId),
                total > 0 ? (completed * 100.0 / total) : 0
        );
    }

    @Override
    public DashboardStatsDto getEmployeeStats(Long employeeId) {
        long total      = taskRepository.countByAssignedTo(employeeId);
        long completed  = taskRepository.countByAssignedToAndStatus(employeeId, TaskStatus.DONE);
        long pending    = taskRepository.countByAssignedToAndStatus(employeeId, TaskStatus.TODO);
        long inProgress = taskRepository.countByAssignedToAndStatus(employeeId, TaskStatus.IN_PROGRESS);

        return new DashboardStatsDto(
                projectRepository.countByEmployeeId(employeeId),
                total,
                completed,
                pending,
                inProgress,
                0,
                total > 0 ? (completed * 100.0 / total) : 0
        );
    }
}

