package com.example.smart_ops_platform.AI_Module.controller.facade;

import com.example.smart_ops_platform.AI_Module.bean.AIRecommendation;
import com.example.smart_ops_platform.AI_Module.controller.converter.AIRecommendationConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.AIRecommendationDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.AIRecommendationService;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.repository.TaskRepository;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class AIRecommendationController {

    private final AIRecommendationService service;
    private final AIRecommendationConverter converter;
    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public AIRecommendationController(
            AIRecommendationService service,
            AIRecommendationConverter converter,
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository) {
        this.service = service;
        this.converter = converter;
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
    }

    @PostMapping
    public ResponseEntity<AIRecommendationDTO> save(@RequestBody AIRecommendationDTO dto) {

        Task task = taskRepository.findById(dto.getTaskId()).orElseThrow();
        Employee employee = employeeRepository.findById(dto.getEmployeeId()).orElseThrow();

        AIRecommendation saved = service.save(converter.toEntity(dto, task, employee));

        return ResponseEntity.ok(converter.toDto(saved));
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<AIRecommendationDTO>> getByTask(@PathVariable Long taskId) {

        Task task = taskRepository.findById(taskId).orElseThrow();

        return ResponseEntity.ok(
                service.findByTask(task)
                        .stream()
                        .map(converter::toDto)
                        .toList());
    }

    @GetMapping("/task/{taskId}/ranked")
    public ResponseEntity<List<AIRecommendationDTO>> getRanked(@PathVariable Long taskId) {

        Task task = taskRepository.findById(taskId).orElseThrow();

        return ResponseEntity.ok(
                service.getRankedRecommendations(task)
                        .stream()
                        .map(converter::toDto)
                        .toList());
    }
}