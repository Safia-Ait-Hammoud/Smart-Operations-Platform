package com.example.smart_ops_platform.AI_Module.controller.converter;

import com.example.smart_ops_platform.AI_Module.bean.AIRecommendation;
import com.example.smart_ops_platform.AI_Module.controller.dto.AIRecommendationDTO;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.stereotype.Component;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class AIRecommendationConverter {

    public AIRecommendationDTO toDto(AIRecommendation entity) {
        AIRecommendationDTO dto = new AIRecommendationDTO();

        dto.setId(entity.getId());
        dto.setScore(entity.getScore());
        dto.setSkillMatchScore(entity.getSkillMatchScore());
        dto.setWorkloadScore(entity.getWorkloadScore());
        dto.setPerformanceScore(entity.getPerformanceScore());
        dto.setIsAccepted(entity.getAccepted());

        dto.setTaskId(entity.getTask().getId());
        dto.setEmployeeId(entity.getEmployee().getId());

        return dto;
    }

    public AIRecommendation toEntity(AIRecommendationDTO dto, Task task, Employee employee) {
        AIRecommendation entity = new AIRecommendation();

        entity.setId(dto.getId());
        entity.setScore(dto.getScore());
        entity.setSkillMatchScore(dto.getSkillMatchScore());
        entity.setWorkloadScore(dto.getWorkloadScore());
        entity.setPerformanceScore(dto.getPerformanceScore());
        entity.setAccepted(dto.getIsAccepted());

        entity.setTask(task);
        entity.setEmployee(employee);

        return entity;
    }
}