package com.example.smart_ops_platform.Project_Management.bean;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.*;
import java.util.List;
import com.example.smart_ops_platform.User_Management.bean.Employee;

@Entity
@Table(name = "skill")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;

    // Côté inverse du ManyToMany avec Task
    @ManyToMany(mappedBy = "requiredSkills",fetch = FetchType.EAGER)
    private List<Task> tasks;

    // Côté inverse du ManyToMany avec Employee (défini dans Employee)
    @ManyToMany(mappedBy = "skills", fetch = FetchType.EAGER)
    private List<Employee> employees;

    // getters / setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }
}

