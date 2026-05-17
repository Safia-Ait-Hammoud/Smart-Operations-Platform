package com.example.smart_ops_platform.AI_Module.service.facade;

import com.example.smart_ops_platform.AI_Module.controller.dto.EmployeeRecommendationDTO;
import com.example.smart_ops_platform.AI_Module.controller.dto.RecommendationRequestDTO;
import java.util.List;

public interface TaskRecommendationService {
    List<EmployeeRecommendationDTO> getTopRecommendations(RecommendationRequestDTO request);
}
