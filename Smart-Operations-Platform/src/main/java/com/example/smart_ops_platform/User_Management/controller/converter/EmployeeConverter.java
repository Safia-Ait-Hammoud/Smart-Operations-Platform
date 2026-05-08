package com.example.smart_ops_platform.User_Management.controller.converter;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeConverter {

    public EmployeeDto toDto(Employee entity) {
        if (entity == null) return null;

        EmployeeDto dto = new EmployeeDto();
        dto.setId(entity.getId());
        dto.setJobTitle(entity.getJobTitle());
        dto.setExperienceLevel(entity.getExperienceLevel());
        dto.setHireDate(entity.getHireDate());


        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
        }


        if (entity.getDepartment() != null) {
            dto.setDepartmentId(entity.getDepartment().getId());
        }


        User user = entity.getUser();
        if (user != null) {
            dto.setFirstName(user.getFirstName());
            dto.setLastName(user.getLastName());
            dto.setEmail(user.getEmail());
            dto.setRole(user.getRole() != null ? user.getRole().toString() : null);
        }

        return dto;
    }

    public Employee toEntity(EmployeeDto dto) {
        if (dto == null) return null;

        Employee entity = new Employee();
        entity.setId(dto.getId());
        entity.setJobTitle(dto.getJobTitle());
        entity.setExperienceLevel(dto.getExperienceLevel());
        entity.setHireDate(dto.getHireDate());



        return entity;
    }

    public List<EmployeeDto> toDtos(List<Employee> entities) {
        if (entities == null) return null;
        return entities.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}