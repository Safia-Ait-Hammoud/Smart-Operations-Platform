package com.example.smart_ops_platform.AI_Module.controller.dto;

import lombok.Data;

import java.util.List;

//DTO pour chaque employé recommandé (réponse vers Angular)

@Data
public class EmployeeRecommendationDTO {
    private Long employeeId;
    private String fullName;
    private String jobTitle;
    private String experienceLevel;
    private Double confidenceScore;
    private Double skillMatchScore;
    private Double skillSimilarity;
    private Integer currentWorkload;
    private Double onTimeRate;
    private List<String> matchingSkills;
}
