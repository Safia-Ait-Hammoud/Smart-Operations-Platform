package com.example.smart_ops_platform.Project_Management.service.impl;

import com.example.smart_ops_platform.AI_Module.repository.AIRecommendationRepository;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import com.example.smart_ops_platform.Project_Management.repository.TaskRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.time.LocalDate;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskRepository repository;
    @Autowired
    private AIRecommendationRepository recommendationRepository;

    @Override
    public List<Task> findAll() { return repository.findAll(); }

    @Override
    public Task findById(Long id) { return repository.findById(id).orElse(null); }

    @Override
    public Task save(Task task) {
        if (task.getTitle() == null || task.getTitle().isEmpty())
            throw new IllegalArgumentException("Le titre est obligatoire");
        task.setCreatedAt(LocalDateTime.now());
        if (task.getStatus() == null) task.setStatus(TaskStatus.TODO);
        return repository.save(task);
    }

    @Override
    public Task update(Task task) {
        if (repository.findById(task.getId()).orElse(null) == null) return null;
        return repository.save(task);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).orElse(null) == null) return -1;
        Task task = repository.findById(id).orElse(null);
        recommendationRepository.deleteByTaskId(id);
        repository.deleteById(id);
        return 1;
    }

    @Override
    public List<Task> findByProjectId(Long projectId) {
        return repository.findByProjectId(projectId);
    }

    @Override
    public List<Task> findByAssignedToId(Long employeeId) {
        return repository.findByAssignedToId(employeeId);
    }

    @Override
    public Task changeStatus(Long taskId, TaskStatus status) {
        Task task = repository.findById(taskId).orElse(null);
        if (task == null) return null;
        task.setStatus(status);
        if (status == TaskStatus.DONE) task.setCompletedAt(LocalDateTime.now());
        return repository.save(task);
    }

    @Override
    public Boolean isOverdue(Long taskId) {
        Task task = repository.findById(taskId).orElse(null);
        if (task == null || task.getDueDate() == null) return false;
        return LocalDate.now().isAfter(task.getDueDate())
                && task.getStatus() != TaskStatus.DONE;
    }

    @Override
    public Double getHoursRatio(Long taskId) {
        Task task = repository.findById(taskId).orElse(null);
        if (task == null || task.getEstimatedHours() == null
                || task.getEstimatedHours() == 0) return 0.0;
        return task.getActualHours() != null
                ? (double) task.getActualHours() / task.getEstimatedHours()
                : 0.0;
    }
}
