package com.example.smart_ops_platform.Project_Management.controller.dto;

public class DashboardStatsDto {

    private long totalProjects;
    private long totalTasks;
    private long completedTasks;
    private long pendingTasks;
    private long inProgressTasks;
    private long totalEmployees;
    private double taskCompletionRate;

    // No-args constructor
    public DashboardStatsDto() {}

    // All-args constructor
    public DashboardStatsDto(
            long totalProjects,
            long totalTasks,
            long completedTasks,
            long pendingTasks,
            long inProgressTasks,
            long totalEmployees,
            double taskCompletionRate
    ) {
        this.totalProjects       = totalProjects;
        this.totalTasks          = totalTasks;
        this.completedTasks      = completedTasks;
        this.pendingTasks        = pendingTasks;
        this.inProgressTasks     = inProgressTasks;
        this.totalEmployees      = totalEmployees;
        this.taskCompletionRate  = taskCompletionRate;
    }

    public long getTotalProjects()            { return totalProjects; }
    public void setTotalProjects(long v)      { this.totalProjects = v; }

    public long getTotalTasks()               { return totalTasks; }
    public void setTotalTasks(long v)         { this.totalTasks = v; }

    public long getCompletedTasks()           { return completedTasks; }
    public void setCompletedTasks(long v)     { this.completedTasks = v; }

    public long getPendingTasks()             { return pendingTasks; }
    public void setPendingTasks(long v)       { this.pendingTasks = v; }

    public long getInProgressTasks()          { return inProgressTasks; }
    public void setInProgressTasks(long v)    { this.inProgressTasks = v; }

    public long getTotalEmployees()           { return totalEmployees; }
    public void setTotalEmployees(long v)     { this.totalEmployees = v; }

    public double getTaskCompletionRate()         { return taskCompletionRate; }
    public void setTaskCompletionRate(double v)   { this.taskCompletionRate = v; }
}
