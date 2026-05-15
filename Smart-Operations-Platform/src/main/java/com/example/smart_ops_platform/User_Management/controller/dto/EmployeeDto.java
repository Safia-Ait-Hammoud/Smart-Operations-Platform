package com.example.smart_ops_platform.User_Management.controller.dto;

import com.example.smart_ops_platform.bean_enums.ExperienceLevel;
import java.time.LocalDate;
import java.util.List;

public class EmployeeDto {
    private Long id;
    private String jobTitle;
    private ExperienceLevel experienceLevel;
    private LocalDate hireDate;
    private Long userId;
    private Long departmentId;
    private List<Long> skillIds;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private UserDto userDto;



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public ExperienceLevel getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(ExperienceLevel experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public void setUserDto(UserDto userDto) {
        this.userDto = userDto;
    }
    public UserDto getUserDto() {
        return userDto;
    }
}