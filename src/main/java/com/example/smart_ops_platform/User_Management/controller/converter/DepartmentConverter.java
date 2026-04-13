package com.example.smart_ops_platform.User_Management.controller.converter;

import com.example.smart_ops_platform.User_Management.bean.Department;
import com.example.smart_ops_platform.User_Management.controller.dto.DepartmentDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class DepartmentConverter {
    public DepartmentDto toDto(Department entity) {
        if (entity == null)
            return null;
        DepartmentDto dto = new DepartmentDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setEmployeeCount(entity.getEmployeeCount());
        return dto;
    }

    public Department toEntity(DepartmentDto dto) {
        if (dto == null)
            return null;
        Department entity = new Department();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    public List<DepartmentDto> toDtos(List<Department> list) {
        if (list == null)
            return new ArrayList<>();
        List<DepartmentDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}
