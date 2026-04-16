package com.example.smart_ops_platform.LeaveManagement.bean;



import com.example.smart_ops_platform.bean_enums.LeaveStatus;
import com.example.smart_ops_platform.bean_enums.LeaveType;
import jakarta.persistence.*;
import org.apache.catalina.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "leave_requests")
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private LeaveType type;

    @Enumerated(EnumType.STRING)
    private LeaveStatus status = LeaveStatus.PENDING;

    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private String managerComment;
    private String hrComment;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Many leave requests can be submitted by one employee
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    // Only a manager can approve/reject
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private User manager;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Integer getDurationInDays() {
        if (startDate != null && endDate != null) {
            return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }
        return 0;
    }

    public Boolean isApending() {
        return this.status == LeaveStatus.PENDING;
    }
}