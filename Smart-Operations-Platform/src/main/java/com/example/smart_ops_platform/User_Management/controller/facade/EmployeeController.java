package com.example.smart_ops_platform.User_Management.controller.facade;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.controller.dto.SkillDto;
import com.example.smart_ops_platform.User_Management.bean.Department;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.controller.converter.EmployeeConverter;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;
import com.example.smart_ops_platform.User_Management.service.facade.DepartmentService;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;

@RestController
@RequestMapping("api/employee/")
public class EmployeeController {
    @Autowired
    private EmployeeService service;
    @Autowired
    private EmployeeConverter converter;
    @Autowired
    private UserService userService;
    @Autowired
    private DepartmentService departmentService;

    @GetMapping("all")
    public ResponseEntity<List<EmployeeDto>> findAll() {
        List<Employee> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("department/{departmentId}")
    public ResponseEntity<List<EmployeeDto>> findByDepartment(@PathVariable Long departmentId) {
        List<Employee> list = service.findByDepartmentId(departmentId);
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("id/{id}")
    public ResponseEntity<EmployeeDto> findById(@PathVariable Long id) {
        Employee e = service.findById(id);
        if (e == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(e));
    }

    @PostMapping("add")
    public ResponseEntity<EmployeeDto> save(@RequestBody EmployeeDto dto) {
        Employee entity = converter.toEntity(dto);

        // Fetch and set the User entity
        if (dto.getUserId() != null) {
            User user = userService.findById(dto.getUserId());
            entity.setUser(user);
        }

        // Fetch and set the Department entity
        if (dto.getDepartmentId() != null) {
            Department department = departmentService.findById(dto.getDepartmentId());
            entity.setDepartment(department);
        }

        Employee saved = service.save(entity);
        if (saved == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<EmployeeDto> update(@RequestBody EmployeeDto dto) {
        Employee entity = converter.toEntity(dto);

        // Fetch and set the User entity
        if (dto.getUserId() != null) {
            User user = userService.findById(dto.getUserId());
            entity.setUser(user);
        }

        // Fetch and set the Department entity
        if (dto.getDepartmentId() != null) {
            Department department = departmentService.findById(dto.getDepartmentId());
            entity.setDepartment(department);
        }

        Employee updated = service.update(entity);
        if (updated == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(converter.toDto(updated));
    }

    @DeleteMapping("id/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = service.deleteById(id);
        if (result > 0)
            return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }


    @GetMapping("manager/{managerId}/team-skills")
    public ResponseEntity<List<SkillDto>> getTeamSkillsByManager(@PathVariable Long managerId) {
        List<Employee> teamMembers = service.findTeamByManagerId(managerId);

        // Extract unique skills from all team members
        Set<Skill> uniqueSkills = new HashSet<>();
        for (Employee emp : teamMembers) {
            if (emp.getSkills() != null) {
                uniqueSkills.addAll(emp.getSkills());
            }
        }

        List<SkillDto> skillDtos = uniqueSkills.stream()
                .map(skill -> {
                    SkillDto dto = new SkillDto();
                    dto.setId(skill.getId());
                    dto.setName(skill.getName());
                    dto.setCategory(skill.getCategory());
                    return dto;
                })
                .collect(Collectors.toList());

        if (skillDtos.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(skillDtos);
    }
    @GetMapping("/{id}/manager-id")
    public ResponseEntity<Long> getEmployeeManagerId(@PathVariable Long id) {
        Long managerId = service.getManagerId(id);
        return ResponseEntity.ok(managerId);
    }
    @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<EmployeeDto>> getManagedEmployees(
            @PathVariable Long managerId) {

        return ResponseEntity.ok(service.getManagedEmployees(managerId));
    }




}