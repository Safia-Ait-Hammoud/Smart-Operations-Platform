package com.example.smart_ops_platform.AI_Module.controller.dto;

import java.time.LocalDate;

public class ProductivityScoreDTO {

    private Long id;
    private Long employeeId;
    private Double score;
    private Integer tasksCompleted;
    private Integer tasksAssigned;
    private Double onTimeDeliveryRate;
    private Integer leaveFrequency;
    private Integer sickLeaveDays;
    private Double hoursRatio;

    private LocalDate periodStart;
    private LocalDate periodEnd;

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

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Integer getTasksCompleted() {
        return tasksCompleted;
    }

    public void setTasksCompleted(Integer tasksCompleted) {
        this.tasksCompleted = tasksCompleted;
    }

    public Integer getTasksAssigned() {
        return tasksAssigned;
    }

    public void setTasksAssigned(Integer tasksAssigned) {
        this.tasksAssigned = tasksAssigned;
    }

    public Double getOnTimeDeliveryRate() {
        return onTimeDeliveryRate;
    }

    public void setOnTimeDeliveryRate(Double onTimeDeliveryRate) {
        this.onTimeDeliveryRate = onTimeDeliveryRate;
    }

    public Integer getLeaveFrequency() {
        return leaveFrequency;
    }

    public void setLeaveFrequency(Integer leaveFrequency) {
        this.leaveFrequency = leaveFrequency;
    }

    public Integer getSickLeaveDays() {
        return sickLeaveDays;
    }

    public void setSickLeaveDays(Integer sickLeaveDays) {
        this.sickLeaveDays = sickLeaveDays;
    }

    public Double getHoursRatio() {
        return hoursRatio;
    }

    public void setHoursRatio(Double hoursRatio) {
        this.hoursRatio = hoursRatio;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }
}