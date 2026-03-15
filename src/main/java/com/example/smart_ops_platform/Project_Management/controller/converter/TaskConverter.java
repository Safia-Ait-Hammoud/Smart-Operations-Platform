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
        BeanUtils.copyProperties(entity, dto);
        // relations : on extrait juste les IDs pour éviter les boucles infinies
        if (entity.getProject() != null) dto.setProjectId(entity.getProject().getId());
        if (entity.getAssignedTo() != null) dto.setAssignedToId(entity.getAssignedTo().getId());
        dto.setRequiredSkills(skillConverter.toDtos(entity.getRequiredSkills()));
        return dto;
    }

    public Task toEntity(TaskDto dto) {
        if (dto == null) return null;
        Task entity = new Task();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    public List<TaskDto> toDtos(List<Task> list) {
        if (list == null) return new ArrayList<>();
        List<TaskDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}