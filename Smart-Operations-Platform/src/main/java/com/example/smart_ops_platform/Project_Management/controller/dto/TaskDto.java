package com.example.smart_ops_platform.Project_Management.controller.dto;

import com.example.smart_ops_platform.bean_enums.Priority;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TaskDto {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;
    private LocalDateTime completedAt;
    private Integer estimatedHours;
    private Integer actualHours;
    private LocalDateTime createdAt;
    private Long projectId;
    private Long assignedToId;
    private String assignedToFirstName;   // ← added
    private String assignedToLastName;    // ← added
    private List<SkillDto> requiredSkills;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Integer estimatedHours) { this.estimatedHours = estimatedHours; }
    public Integer getActualHours() { return actualHours; }
    public void setActualHours(Integer actualHours) { this.actualHours = actualHours; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public Long getAssignedToId() { return assignedToId; }
    public void setAssignedToId(Long assignedToId) { this.assignedToId = assignedToId; }
    public String getAssignedToFirstName() { return assignedToFirstName; }
    public void setAssignedToFirstName(String assignedToFirstName) { this.assignedToFirstName = assignedToFirstName; }
    public String getAssignedToLastName() { return assignedToLastName; }
    public void setAssignedToLastName(String assignedToLastName) { this.assignedToLastName = assignedToLastName; }
    public List<SkillDto> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<SkillDto> requiredSkills) { this.requiredSkills = requiredSkills; }
}