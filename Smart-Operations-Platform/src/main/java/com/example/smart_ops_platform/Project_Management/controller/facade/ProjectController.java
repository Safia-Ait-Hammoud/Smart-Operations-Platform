package com.example.smart_ops_platform.Project_Management.controller.facade;

import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.bean_enums.ProjectStatus;
import com.example.smart_ops_platform.Project_Management.controller.converter.ProjectConverter;
import com.example.smart_ops_platform.Project_Management.controller.dto.ProjectDto;
import com.example.smart_ops_platform.Project_Management.service.facade.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/project/")
public class ProjectController {

    @Autowired private ProjectService service;
    @Autowired private ProjectConverter converter;

    @GetMapping("all")
    public ResponseEntity<List<ProjectDto>> findAll() {
        List<Project> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    // MANAGER — only their projects
    @GetMapping("manager/{managerId}")
    public ResponseEntity<List<ProjectDto>> findByManager(@PathVariable Long managerId) {
        List<Project> list = service.findByManagerId(managerId);
        if (list == null || list.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    // EMPLOYEE — projects they have tasks in
    @GetMapping("employee/{employeeId}")
    public ResponseEntity<List<ProjectDto>> findByEmployee(@PathVariable Long employeeId) {
        List<Project> list = service.findByEmployeeId(employeeId);
        if (list == null || list.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("id/{id}")
    public ResponseEntity<ProjectDto> findById(@PathVariable Long id) {
        Project p = service.findById(id);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(p));
    }

    @GetMapping("status/{status}")
    public ResponseEntity<List<ProjectDto>> findByStatus(@PathVariable ProjectStatus status) {
        List<Project> list = service.findByStatus(status);
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @PostMapping("add")
    public ResponseEntity<ProjectDto> save(@RequestBody ProjectDto dto) {
        Project saved = service.save(converter.toEntity(dto));
        if (saved == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<ProjectDto> update(@RequestBody ProjectDto dto) {
        Project updated = service.update(converter.toEntity(dto));
        if (updated == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(converter.toDto(updated));
    }

    @DeleteMapping("id/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = service.deleteById(id);
        if (result > 0) return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }

    @GetMapping("id/{id}/progress")
    public ResponseEntity<Integer> getProgress(@PathVariable Long id) {
        Integer progress = service.getProgress(id);
        if (progress == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(progress);
    }

    @GetMapping("id/{id}/remaining-days")
    public ResponseEntity<Integer> getRemainingDays(@PathVariable Long id) {
        Integer days = service.getRemainingDays(id);
        if (days == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(days);
    }
}