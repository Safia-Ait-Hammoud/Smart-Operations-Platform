package com.example.smart_ops_platform.AI_Module.controller.facade;

import com.example.smart_ops_platform.AI_Module.controller.converter.ProductivityScoreConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.ProductivityScoreService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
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

    @GetMapping
    public ResponseEntity<List<ProductivityScoreDTO>> getAll() {
        List<ProductivityScoreDTO> scores = service.findAll();
        if (scores.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(scores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductivityScoreDTO> findById(@PathVariable Long id) {
        ProductivityScoreDTO dto = service.findById(id);
        if (dto == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<ProductivityScoreDTO> save(@RequestBody ProductivityScoreDTO dto) {
        Employee employee = employeeRepository.findById(dto.getEmployeeId()).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(
                converter.toDto(service.save(converter.toEntity(dto, employee))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductivityScoreDTO> update(@PathVariable Long id, @RequestBody ProductivityScoreDTO dto) {
        dto.setId(id);
        ProductivityScoreDTO updated = service.update(dto);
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
    public ResponseEntity<List<ProductivityScoreDTO>> getByEmployee(@PathVariable Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElseThrow();
        return ResponseEntity.ok(
                service.findByEmployee(employee)
                        .stream()
                        .map(converter::toDto)
                        .toList());
    }
}