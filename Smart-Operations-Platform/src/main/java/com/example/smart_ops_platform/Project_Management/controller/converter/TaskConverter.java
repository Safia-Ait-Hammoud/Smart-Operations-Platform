package com.example.smart_ops_platform.Project_Management.controller.converter;

import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.controller.dto.TaskDto;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class TaskConverter {

    @Autowired
    private SkillConverter skillConverter;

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
        return entity;
    }

    public List<TaskDto> toDtos(List<Task> list) {
        if (list == null) return new ArrayList<>();
        List<TaskDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}