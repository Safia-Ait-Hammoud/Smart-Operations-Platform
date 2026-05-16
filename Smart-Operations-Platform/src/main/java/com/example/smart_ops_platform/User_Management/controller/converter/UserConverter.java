package com.example.smart_ops_platform.User_Management.controller.converter;

import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.controller.dto.UserDto;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;



@Component
public class UserConverter {

    @Autowired
    private EmployeeRepository employeeRepository;
    public UserDto toDto(User entity) {
        if (entity == null)
            return null;
        UserDto dto = new UserDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setIsActive(entity.getactive());
        employeeRepository.findByUserId(entity.getId())
                .ifPresent(emp -> dto.setEmployeeId(emp.getUser().getId()));
        return dto;
    }

    public User toEntity(UserDto dto) {
        if (dto == null)
            return null;
        User entity = new User();
        BeanUtils.copyProperties(dto, entity);
        entity.setactive(dto.getIsActive());
        return entity;
    }

    public List<UserDto> toDtos(List<User> list) {
        if (list == null)
            return new ArrayList<>();
        List<UserDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}
