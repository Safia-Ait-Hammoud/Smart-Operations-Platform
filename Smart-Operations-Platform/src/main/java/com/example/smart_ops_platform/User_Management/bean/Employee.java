package com.example.smart_ops_platform.User_Management.bean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.example.smart_ops_platform.bean_enums.Role;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.bean_enums.ExperienceLevel;
import jakarta.persistence.*;
import com.example.smart_ops_platform.User_Management.bean.User;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobTitle;

    @Enumerated(EnumType.STRING)
    private ExperienceLevel experienceLevel;

    private LocalDate hireDate;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToMany
    @JoinTable(name = "employee_skills", joinColumns = @JoinColumn(name = "employee_id"), inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private List<Skill> skills;

    public Integer getCurrentWorkload() {
        return 2;
    }

    public Double getOnTimeRate() {
        return 2.2;
    }

    public Integer getTasksCompleted() {
        return 2;
    }

    public Integer getConsecutiveOverdueWeeks() {
        return 2;
    }

    public Boolean isAvailable() {
        return true;
    }

    // getters & setters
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
    }
}
