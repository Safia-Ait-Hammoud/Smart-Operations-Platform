package com.example.smart_ops_platform.User_Management.controller.converter;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.service.facade.SkillService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeConverter {

    private final UserConverter userConverter;
    private final SkillService skillService;

    public EmployeeConverter(UserConverter userConverter,  SkillService skillService) {
        this.userConverter = userConverter;
        this.skillService= skillService;
    }

    public EmployeeDto toDto(Employee entity) {
        if (entity == null) return null;
        EmployeeDto dto = new EmployeeDto();

        dto.setId(entity.getId());
        dto.setJobTitle(entity.getJobTitle());
        dto.setExperienceLevel(entity.getExperienceLevel());
        dto.setHireDate(entity.getHireDate());

        if (entity.getDepartment() != null) {
            dto.setDepartmentId(entity.getDepartment().getId());
        }
        if (entity.getSkills() != null && !entity.getSkills().isEmpty()) {
            dto.setSkillIds(
                    entity.getSkills().stream()
                            .map(Skill::getId)
                            .collect(Collectors.toList())
            );
        } else {
            dto.setSkillIds(new ArrayList<>());
        }

        dto.setUserDto(userConverter.toDto(entity.getUser()));
        return dto;
    }

    public Employee toEntity(EmployeeDto dto) {
        if (dto == null) return null;

        Employee entity = new Employee();
        entity.setId(dto.getId());
        entity.setJobTitle(dto.getJobTitle());
        entity.setExperienceLevel(dto.getExperienceLevel());
        entity.setHireDate(dto.getHireDate());
        entity.setUser(userConverter.toEntity(dto.getUserDto()));
        if (dto.getSkillIds() != null && !dto.getSkillIds().isEmpty()) {
            List<Skill> skills = dto.getSkillIds().stream()
                    .map(id -> skillService.findById(id))
                    .filter(skill -> skill != null)
                    .collect(Collectors.toList());
            entity.setSkills(skills);
        } else {
            entity.setSkills(new ArrayList<>());
        }

        return entity;
    }

    public List<EmployeeDto> toDtos(List<Employee> entities) {
        if (entities == null) return null;
        return entities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }




}