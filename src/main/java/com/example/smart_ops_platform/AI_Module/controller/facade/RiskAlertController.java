package com.example.smart_ops_platform.AI_Module.controller.facade;

import com.example.smart_ops_platform.AI_Module.controller.converter.RiskAlertConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.RiskAlertDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.RiskAlertService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/risk-alerts")
public class RiskAlertController {

    private final RiskAlertService service;
    private final RiskAlertConverter converter;
    private final EmployeeRepository employeeRepository;

    public RiskAlertController(
            RiskAlertService service,
            RiskAlertConverter converter,
            EmployeeRepository employeeRepository) {
        this.service = service;
        this.converter = converter;
        this.employeeRepository = employeeRepository;
    }

    @PostMapping
    public ResponseEntity<RiskAlertDTO> save(@RequestBody RiskAlertDTO dto) {

        Employee employee = employeeRepository.findById(dto.getEmployeeId()).orElseThrow();

        return ResponseEntity.ok(
                converter.toDto(service.save(converter.toEntity(dto, employee))));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<RiskAlertDTO>> getByEmployee(@PathVariable Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId).orElseThrow();

        return ResponseEntity.ok(
                service.findByEmployee(employee)
                        .stream()
                        .map(converter::toDto)
                        .toList());
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<RiskAlertDTO> resolve(@PathVariable Long id) {

        return ResponseEntity.ok(
                converter.toDto(service.resolve(id)));
    }
}