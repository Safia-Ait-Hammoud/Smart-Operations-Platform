package com.example.smart_ops_platform.User_Management.bean;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.bean_enums.ExperienceLevel;
import com.example.smart_ops_platform.bean_enums.TaskStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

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


    @OneToMany(mappedBy = "assignedTo")
    private List<Task> tasks;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToMany
    @JoinTable(name = "employee_skills", joinColumns = @JoinColumn(name = "employee_id"), inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private List<Skill> skills;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private Employee manager;

    public Integer getCurrentWorkload() {
        if (tasks == null || tasks.isEmpty()) return 0;
        return (int) tasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.DONE)
                .count();
    }

    public Double getOnTimeRate() {
        if (tasks == null || tasks.isEmpty()) return 0.0;
        List<Task> completed = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE
                        && t.getCompletedAt() != null
                        && t.getDueDate() != null)
                .collect(Collectors.toList());
        if (completed.isEmpty()) return 0.0;
        long onTime = completed.stream()
                .filter(t -> !t.getCompletedAt().toLocalDate().isAfter(t.getDueDate()))
                .count();
        return (double) onTime / completed.size() * 100;
    }

    public Integer getTasksCompleted() {
        if (tasks == null || tasks.isEmpty()) return 0;
        return (int) tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count();
    }

    public Integer getConsecutiveOverdueWeeks() {
        if (tasks == null || tasks.isEmpty()) return 0;
        LocalDate now = LocalDate.now();
        return (int) tasks.stream()
                .filter(t -> t.getDueDate() != null
                        && t.getDueDate().isBefore(now)
                        && t.getStatus() != TaskStatus.DONE)
                .count();
    }

    public Boolean isAvailable() {
        return getCurrentWorkload() < 5;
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
    public Employee getManager() {
        return manager;
    }
    public void setManager(Employee manager) {
        this.manager = manager;
    }
    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
}