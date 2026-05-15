package com.example.smart_ops_platform.Project_Management.service.facade;

import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import java.util.List;


public interface TaskService {
    List<Task> findAll();
    Task findById(Long id);
    Task save(Task task);
    Task update(Task task);
    int deleteById(Long id);
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssignedToId(Long employeeId);
    Task changeStatus(Long taskId, TaskStatus status);
    Boolean isOverdue(Long taskId);
    Double getHoursRatio(Long taskId);
}