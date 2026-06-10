package com.example.smart_ops_platform.AI_Module.controller.facade;

import java.time.LocalDateTime;
import java.util.List;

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

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.AI_Module.controller.converter.RiskAlertConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.RiskAlertDTO;
import com.example.smart_ops_platform.AI_Module.repository.RiskAlertRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.RiskAlertService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;

@RestController
@RequestMapping("/api/risk-alerts")
public class RiskAlertController {
    private final RiskAlertService service;
    private final RiskAlertConverter converter;
    private final EmployeeRepository employeeRepository;
    private final RiskAlertRepository RiskAlertRepository;

    public RiskAlertController(
            RiskAlertService service,
            RiskAlertConverter converter,
            EmployeeRepository employeeRepository,
            RiskAlertRepository RiskAlertRepository) {
        this.service = service;
        this.converter = converter;
        this.employeeRepository = employeeRepository;
        this.RiskAlertRepository = RiskAlertRepository;
    }

    @GetMapping
    public ResponseEntity<List<RiskAlertDTO>> getAll() {
        List<RiskAlertDTO> alerts = service.findAllUnresolved();
        if (alerts.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RiskAlertDTO> findById(@PathVariable Long id) {
        RiskAlertDTO dto = service.findById(id);
        if (dto == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<RiskAlertDTO> save(@RequestBody RiskAlertDTO dto) {
        Employee employee = employeeRepository.findById(dto.getEmployeeId()).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(
                converter.toDto(service.save(converter.toEntity(dto, employee))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RiskAlertDTO> update(@PathVariable Long id, @RequestBody RiskAlertDTO dto) {
        dto.setId(id);
        RiskAlertDTO updated = service.update(dto);
        if (updated == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = service.deleteById(id);
        if (result > 0)
            return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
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

    @PostMapping("/predict")
    public RiskAlert create(@RequestBody RiskAlertDTO dto) {

        RiskAlertDTO result = service.predictRisk(dto);

        RiskAlert alert = new RiskAlert();
        alert.setEmployee(employeeRepository.findById(dto.getEmployeeId()).orElseThrow());
        alert.setRiskLevel(result.getRiskLevel());
        alert.setRiskType(result.getRiskType());
        alert.setDescription(result.getDescription());
        alert.setCreatedAt(LocalDateTime.now());

        return RiskAlertRepository.save(alert);
    }
}