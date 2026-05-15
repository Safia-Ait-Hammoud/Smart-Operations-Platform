package com.example.smart_ops_platform.Project_Management.controller.converter;

import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.controller.dto.TaskDto;
import com.example.smart_ops_platform.Project_Management.repository.ProjectRepository;
import com.example.smart_ops_platform.Project_Management.repository.SkillRepository;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class TaskConverter {

    @Autowired
    private SkillConverter skillConverter;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private SkillRepository skillRepository;

    public TaskDto toDto(Task entity) {
        if (entity == null) return null;
        TaskDto dto = new TaskDto();
        BeanUtils.copyProperties(entity, dto, "assignedTo", "project", "requiredSkills");
        if (entity.getProject() != null) dto.setProjectId(entity.getProject().getId());
        // Employee has @OneToOne with User — names are on getUser()
        if (entity.getAssignedTo() != null) {
            dto.setAssignedToId(entity.getAssignedTo().getId());
            if (entity.getAssignedTo().getUser() != null) {
                dto.setAssignedToFirstName(entity.getAssignedTo().getUser().getFirstName());
                dto.setAssignedToLastName(entity.getAssignedTo().getUser().getLastName());
            }
        }
        dto.setRequiredSkills(skillConverter.toDtos(entity.getRequiredSkills()));
        return dto;
    }

    public Task toEntity(TaskDto dto) {
        if (dto == null) return null;
        Task entity = new Task();
        BeanUtils.copyProperties(dto, entity, "assignedToId", "assignedToFirstName", "assignedToLastName", "projectId", "requiredSkills");

        if (dto.getProjectId() != null)
            projectRepository.findById(dto.getProjectId())
                    .ifPresent(entity::setProject);

        if (dto.getAssignedToId() != null)
            employeeRepository.findById(dto.getAssignedToId())
                    .ifPresent(entity::setAssignedTo);

        if (dto.getRequiredSkills() != null && !dto.getRequiredSkills().isEmpty()) {
            List<Long> ids = dto.getRequiredSkills().stream()
                    .map(s -> s.getId())
                    .filter(id -> id != null && id != 0)
                    .collect(java.util.stream.Collectors.toList());
            if (!ids.isEmpty())
                entity.setRequiredSkills(skillRepository.findAllById(ids));
        }
        return entity;
    }

    public List<TaskDto> toDtos(List<Task> list) {
        if (list == null) return new ArrayList<>();
        List<TaskDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}