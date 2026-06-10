package com.example.smart_ops_platform.AI_Module.controller.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

//DTO pour la requête de recommandation

@Data
public class RecommendationRequestDTO {
    private String title;
    private List<String> requiredSkills;
    private LocalDate dueDate;
    private Integer estimatedHours;
    private String priority;
}
