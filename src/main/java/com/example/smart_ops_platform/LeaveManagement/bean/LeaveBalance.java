package com.example.smart_ops_platform.LeaveManagement.bean;


import jakarta.persistence.*;
import com.example.smart_ops_platform.User_Management.bean.User;


@Entity
@Table(name = "leave_balances")
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer year;
    private Integer totalAnnualDays;
    private Integer usedDays;
    private Integer balanceStartDays;
    private Integer usedSickDays;

    // Each leave balance belongs to one employee (one-to-one)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private User employee;

    public Integer getRemainingAnnualDays() {
        return (totalAnnualDays != null ? totalAnnualDays : 0)
                + (balanceStartDays != null ? balanceStartDays : 0)
                - (usedDays != null ? usedDays : 0);
    }

    public Integer getRemainingUsedSickDays() {
        return usedSickDays != null ? usedSickDays : 0;
    }

    public Boolean hasEnoughBalance(Integer requestedDays) {
        return getRemainingAnnualDays() >= requestedDays;
    }
}