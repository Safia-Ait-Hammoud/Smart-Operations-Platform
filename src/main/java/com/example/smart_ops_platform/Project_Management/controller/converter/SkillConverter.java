package com.example.smart_ops_platform.Project_Management.controller.converter;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.controller.dto.SkillDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class SkillConverter {

    public SkillDto toDto(Skill entity) {
        if (entity == null) return null;
        SkillDto dto = new SkillDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public Skill toEntity(SkillDto dto) {
        if (dto == null) return null;
        Skill entity = new Skill();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }

    public List<SkillDto> toDtos(List<Skill> list) {
        if (list == null) return new ArrayList<>();
        List<SkillDto> dtos = new ArrayList<>();
        list.forEach(e -> dtos.add(toDto(e)));
        return dtos;
    }
}
