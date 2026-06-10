package com.example.smart_ops_platform.AI_Module.controller.facade;

import com.example.smart_ops_platform.AI_Module.controller.converter.ProductivityScoreConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.ProductivityScoreService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    // POST /api/productivity/compute/{employeeId}?periodStart=2025-04-28&periodEnd=2025-05-04
    @PostMapping("/compute/{employeeId}")
    public ResponseEntity<ProductivityScoreDTO> compute(
            @PathVariable Long employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        try {
            return ResponseEntity.ok(service.computeAndSave(employeeId, periodStart, periodEnd));
        } catch (Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(null);
    }
    }

    // GET /api/productivity/employee/{employeeId}/latest
    @GetMapping("/employee/{employeeId}/latest")
    public ResponseEntity<ProductivityScoreDTO> getLatest(@PathVariable Long employeeId) {
        try {
            return ResponseEntity.ok(service.getLatestByEmployee(employeeId));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/productivity/employee/{employeeId}/history
    @GetMapping("/employee/{employeeId}/history")
    public ResponseEntity<List<ProductivityScoreDTO>> getHistory(@PathVariable Long employeeId) {
        List<ProductivityScoreDTO> result = service.getAllByEmployee(employeeId);
        if (result.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(result);
    }
}