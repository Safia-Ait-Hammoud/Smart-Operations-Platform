package com.example.smart_ops_platform.LeaveManagement.controller.dto;

public class LeaveBalanceDto {
    private Long id;
    private Integer year;
    private Integer totalAnnualDays;
    private Integer usedDays;
    private Integer balanceStartDays;
    private Integer usedSickDays;
    private Long employeeId;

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

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}
