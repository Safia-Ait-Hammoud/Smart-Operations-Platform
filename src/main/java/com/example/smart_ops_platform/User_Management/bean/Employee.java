package com.example.smart_ops_platform.User_Management.bean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.management.relation.Role;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.bean_enums.ExperienceLevel;
import jakarta.persistence.*;
import org.apache.catalina.User;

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
    @JoinTable(
            name = "employee_skills",
            joinColumns = @JoinColumn(name = "employee_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills;

    public Integer getCurrentWorkload() { ... }
    public Double getOnTimeRate() { ... }
    public Integer getTasksCompleted() { ... }
    public Integer getConsecutiveOverdueWeeks() { ... }
    public Boolean isAvailable() { ... }

    // getters & setters
}
