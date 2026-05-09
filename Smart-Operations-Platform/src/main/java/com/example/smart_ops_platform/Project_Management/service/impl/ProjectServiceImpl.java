package com.example.smart_ops_platform.Project_Management.service.impl;

import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.bean_enums.ProjectStatus;
import com.example.smart_ops_platform.Project_Management.repository.ProjectRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectRepository repository;

    @Override
    public List<Project> findAll() {
        return repository.findAll();
    }
    @Override
    public List<Project> findByManagerId(Long managerId) {
        return repository.findByManagerId(managerId);
    }

    @Override
    public List<Project> findByEmployeeId(Long employeeId) {
        return repository.findByEmployeeId(employeeId);
    }


    @Override
    public Project findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Project save(Project project) {
        if (project.getName() == null || project.getName().isEmpty())
            throw new IllegalArgumentException("Le nom du projet est obligatoire");
        if (repository.findByName(project.getName()) != null)
            return null; // déjà existant
        if (project.getEndDate() != null && project.getStartDate() != null &&
                project.getEndDate().isBefore(project.getStartDate()))
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        project.setCreatedAt(LocalDateTime.now());
        return repository.save(project);
    }

    @Override
    public Project update(Project project) {
        if (repository.findById(project.getId()).orElse(null) == null)
            return null;
        return repository.save(project);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).orElse(null) == null) return -1;
        repository.deleteById(id);
        return 1;
    }

    @Override
    public List<Project> findByStatus(ProjectStatus status) {
        return repository.findByStatus(status);
    }

    @Override
    public Integer getProgress(Long projectId) {
        Project project = repository.findById(projectId).orElse(null);
        if (project == null || project.getTasks() == null || project.getTasks().isEmpty())
            return 0;
        long done = project.getTasks().stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count();
        return (int) ((done * 100) / project.getTasks().size());
    }

    @Override
    public Integer getRemainingDays(Long projectId) {
        Project project = repository.findById(projectId).orElse(null);
        if (project == null || project.getEndDate() == null) return null;
        return (int) ChronoUnit.DAYS.between(LocalDate.now(), project.getEndDate());
    }
}
