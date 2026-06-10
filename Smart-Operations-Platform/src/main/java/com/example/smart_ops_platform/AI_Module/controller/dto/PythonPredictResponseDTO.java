package com.example.smart_ops_platform.AI_Module.controller.dto;

//DTO pour la réponse Python
import lombok.Data;

@Data
public class PythonPredictResponseDTO {
    private Integer success;
    private Double confidence;
    private Double skillSimilarity;
    private String modelVersion;
    private String timestamp;
}
