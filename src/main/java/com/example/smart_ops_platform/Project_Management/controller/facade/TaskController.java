package com.example.smart_ops_platform.Project_Management.controller.facade;

import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import com.example.smart_ops_platform.Project_Management.controller.converter.TaskConverter;
import com.example.smart_ops_platform.Project_Management.controller.dto.TaskDto;
import com.example.smart_ops_platform.Project_Management.service.facade.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/task/")
public class TaskController {

    @Autowired private TaskService service;
    @Autowired private TaskConverter converter;

    @GetMapping("all")
    public ResponseEntity<List<TaskDto>> findAll() {
        List<Task> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("id/{id}")
    public ResponseEntity<TaskDto> findById(@PathVariable Long id) {
        Task t = service.findById(id);
        if (t == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(t));
    }

    @GetMapping("project/{projectId}")
    public ResponseEntity<List<TaskDto>> findByProject(@PathVariable Long projectId) {
        List<Task> list = service.findByProjectId(projectId);
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("employee/{employeeId}")
    public ResponseEntity<List<TaskDto>> findByEmployee(@PathVariable Long employeeId) {
        List<Task> list = service.findByAssignedToId(employeeId);
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @PostMapping("add")
    public ResponseEntity<TaskDto> save(@RequestBody TaskDto dto) {
        Task saved = service.save(converter.toEntity(dto));
        if (saved == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<TaskDto> update(@RequestBody TaskDto dto) {
        Task updated = service.update(converter.toEntity(dto));
        if (updated == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(converter.toDto(updated));
    }

    @PutMapping("id/{id}/status/{status}")
    public ResponseEntity<TaskDto> changeStatus(@PathVariable Long id,
                                                @PathVariable TaskStatus status) {
        Task updated = service.changeStatus(id, status);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(updated));
    }

    @DeleteMapping("id/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = service.deleteById(id);
        if (result > 0) return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }

    @GetMapping("id/{id}/overdue")
    public ResponseEntity<Boolean> isOverdue(@PathVariable Long id) {
        Boolean result = service.isOverdue(id);
        if (result == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(result);
    }

    @GetMapping("id/{id}/hours-ratio")
    public ResponseEntity<Double> getHoursRatio(@PathVariable Long id) {
        Double ratio = service.getHoursRatio(id);
        if (ratio == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(ratio);
    }
}