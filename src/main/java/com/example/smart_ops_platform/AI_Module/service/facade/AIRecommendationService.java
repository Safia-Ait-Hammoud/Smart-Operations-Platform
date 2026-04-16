package com.example.smart_ops_platform.AI_Module.service.facade;

import com.example.smart_ops_platform.AI_Module.bean.AIRecommendation;
import com.example.smart_ops_platform.AI_Module.controller.dto.AIRecommendationDTO;
import com.example.smart_ops_platform.Project_Management.bean.Task;

import java.util.List;

public interface AIRecommendationService {

    AIRecommendation save(AIRecommendation recommendation);

    List<AIRecommendation> findByTask(Task task);

    List<AIRecommendation> getRankedRecommendations(Task task);

    List<AIRecommendationDTO> findAll();

    AIRecommendationDTO findById(Long id);

    AIRecommendationDTO update(AIRecommendationDTO dto);

    int deleteById(Long id);
}