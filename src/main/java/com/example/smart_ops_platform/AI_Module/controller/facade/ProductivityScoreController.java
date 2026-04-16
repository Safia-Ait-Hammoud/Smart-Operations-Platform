package com.example.smart_ops_platform.AI_Module.controller.facade;

import com.example.smart_ops_platform.AI_Module.controller.converter.ProductivityScoreConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.ProductivityScoreService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productivity")
public class ProductivityScoreController {

    private final ProductivityScoreService service;
    private final ProductivityScoreConverter converter;
    private final EmployeeRepository employeeRepository;

    public ProductivityScoreController(
            ProductivityScoreService service,
            ProductivityScoreConverter converter,
            EmployeeRepository employeeRepository) {
        this.service = service;
        this.converter = converter;
        this.employeeRepository = employeeRepository;
    }

    @PostMapping
    public ResponseEntity<ProductivityScoreDTO> save(@RequestBody ProductivityScoreDTO dto) {

        Employee employee = employeeRepository.findById(dto.getEmployeeId()).orElseThrow();

        return ResponseEntity.ok(
                converter.toDto(service.save(converter.toEntity(dto, employee))));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ProductivityScoreDTO>> getByEmployee(@PathVariable Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId).orElseThrow();

        return ResponseEntity.ok(
                service.findByEmployee(employee)
                        .stream()
                        .map(converter::toDto)
                        .toList());
    }
}