package com.example.smart_ops_platform.Project_Management.controller.converter;

import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.controller.dto.ProjectDto;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProjectConverter {

    @Autowired
    private TaskConverter taskConverter;
    @Autowired private EmployeeRepository employeeRepository;

    public ProjectDto toDto(Project entity) {
        if (entity == null) return null;
        ProjectDto dto = new ProjectDto();
        BeanUtils.copyProperties(entity, dto, "manager", "tasks");
        dto.setTasks(taskConverter.toDtos(entity.getTasks()));
        // Employee has @OneToOne with User — names are on getUser()
        if (entity.getManager() != null && entity.getManager().getUser() != null) {
            dto.setManagerId(entity.getManager().getId());
            dto.setManagerFirstName(entity.getManager().getUser().getFirstName());
            dto.setManagerLastName(entity.getManager().getUser().getLastName());
        }
        return dto;
    }


    public Project toEntity(ProjectDto dto) {
        if (dto == null) return null;
        Project project = new Project();

        project.setId(dto.getId());
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setStatus(dto.getStatus());
        project.setPriority(dto.getPriority());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        // createdAt set by service, not here

        // Resolve manager
        if (dto.getManagerId() != null) {
            employeeRepository.findById(dto.getManagerId())
                    .ifPresent(project::setManager);
        }

        // Resolve tasks + their assignees
        if (dto.getTasks() != null) {
            List<Task> tasks = dto.getTasks().stream().map(taskDto -> {
                Task task = new Task();
                task.setTitle(taskDto.getTitle());
                task.setDescription(taskDto.getDescription());
                task.setStatus(taskDto.getStatus());
                task.setPriority(taskDto.getPriority());
                task.setDueDate(taskDto.getDueDate());
                task.setEstimatedHours(taskDto.getEstimatedHours());
                task.setProject(project);


                if (taskDto.getAssignedToId() != null) {
                    employeeRepository.findById(taskDto.getAssignedToId())
                            .ifPresent(task::setAssignedTo);
                }
                return task;
            }).toList();
            project.setTasks(tasks);
        }

        return project;
    }

    public List<ProjectDto> toDtos(List<Project> list) {
        if (list == null) return new ArrayList<>();
        List<ProjectDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}