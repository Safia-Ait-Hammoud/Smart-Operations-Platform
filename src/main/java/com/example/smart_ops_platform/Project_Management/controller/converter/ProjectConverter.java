package com.example.smart_ops_platform.Project_Management.controller.converter;

import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.Project_Management.controller.dto.ProjectDto;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProjectConverter {

    @Autowired
    private TaskConverter taskConverter;

    public ProjectDto toDto(Project entity) {
        if (entity == null) return null;
        ProjectDto dto = new ProjectDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setTasks(taskConverter.toDtos(entity.getTasks()));
        return dto;
    }

    public Project toEntity(ProjectDto dto) {
        if (dto == null) return null;
        Project entity = new Project();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    public List<ProjectDto> toDtos(List<Project> list) {
        if (list == null) return new ArrayList<>();
        List<ProjectDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}
