package com.example.smart_ops_platform.User_Management.controller.converter;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class EmployeeConverter {
    public EmployeeDto toDto(Employee entity) {
        if (entity == null)
            return null;
        EmployeeDto dto = new EmployeeDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public Employee toEntity(EmployeeDto dto) {
        if (dto == null)
            return null;
        Employee entity = new Employee();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    public List<EmployeeDto> toDtos(List<Employee> list) {
        if (list == null)
            return new ArrayList<>();
        List<EmployeeDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}
