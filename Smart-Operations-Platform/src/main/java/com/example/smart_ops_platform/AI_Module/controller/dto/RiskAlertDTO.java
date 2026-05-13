package com.example.smart_ops_platform.AI_Module.controller.dto;

import com.example.smart_ops_platform.bean_enums.RiskLevel;
import java.time.LocalDateTime;

public class RiskAlertDTO {

    private Long id;
    private Long employeeId;

    private RiskLevel riskLevel;
    private String riskType;
    private String confidence;
    private Boolean notifyHr;
    private String description;

    private Boolean isResolved;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRiskType() {
        return riskType;
    }

    public void setRiskType(String riskType) {
        this.riskType = riskType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsResolved() {
        return isResolved;
    }

    public void setIsResolved(Boolean isResolved) {
        this.isResolved = isResolved;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getConfidence() {
        return confidence;
    }

    public void setConfidence(String confidence) {
        this.confidence = confidence;
    }

    public Boolean getNotifyHr() {
        return notifyHr;
    }

    public void setNotifyHr(Boolean notifyHr) {
        this.notifyHr = notifyHr;
    }
}