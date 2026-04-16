package com.example.smart_ops_platform.AI_Module.bean;

import jakarta.persistence.*;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import java.time.LocalDate;

@Entity
@Table(name = "productivity_scores")
public class ProductivityScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    private Double score;
    private Integer tasksCompleted;
    private Integer tasksAssigned;
    private Double onTimeDeliveryRate;
    private Integer leaveFrequency;
    private Integer sickLeaveDays;
    private Double hoursRatio;

    private LocalDate periodStart;
    private LocalDate periodEnd;

    public Double getCompletionRate() {
        if (tasksAssigned == null || tasksAssigned == 0)
            return 0.0;
        return (double) tasksCompleted / tasksAssigned;
    }

    public String getTrend() {
        return "STABLE";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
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