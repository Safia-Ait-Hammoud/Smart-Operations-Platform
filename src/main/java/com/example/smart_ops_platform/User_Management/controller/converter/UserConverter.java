package com.example.smart_ops_platform.User_Management.controller.converter;

import com.example.smart_ops_platform.User_Management.bean.user;
import com.example.smart_ops_platform.User_Management.controller.dto.UserDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserConverter {
    public UserDto toDto(user entity) {
        if (entity == null)
            return null;
        UserDto dto = new UserDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public user toEntity(UserDto dto) {
        if (dto == null)
            return null;
        user entity = new user();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    public List<UserDto> toDtos(List<user> list) {
        if (list == null)
            return new ArrayList<>();
        List<UserDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}
