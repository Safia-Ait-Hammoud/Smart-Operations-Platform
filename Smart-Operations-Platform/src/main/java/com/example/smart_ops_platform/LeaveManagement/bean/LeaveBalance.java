package com.example.smart_ops_platform.LeaveManagement.bean;

import jakarta.persistence.*;
import com.example.smart_ops_platform.User_Management.bean.User;

@Entity
@Table(name = "leave_balances")
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "balance_year")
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Integer getTotalAnnualDays() {
        return totalAnnualDays;
    }

    public void setTotalAnnualDays(Integer totalAnnualDays) {
        this.totalAnnualDays = totalAnnualDays;
    }

    public Integer getUsedDays() {
        return usedDays;
    }

    public void setUsedDays(Integer usedDays) {
        this.usedDays = usedDays;
    }

    public Integer getBalanceStartDays() {
        return balanceStartDays;
    }

    public void setBalanceStartDays(Integer balanceStartDays) {
        this.balanceStartDays = balanceStartDays;
    }

    public Integer getUsedSickDays() {
        return usedSickDays;
    }

    public void setUsedSickDays(Integer usedSickDays) {
        this.usedSickDays = usedSickDays;
    }

    public User getEmployee() {
        return employee;
    }

    public void setEmployee(User employee) {
        this.employee = employee;
    }
}