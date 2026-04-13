package com.example.smart_ops_platform.User_Management.controller.facade;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.controller.converter.EmployeeConverter;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/employee/")
public class EmployeeController {
    @Autowired
    private EmployeeService service;
    @Autowired
    private EmployeeConverter converter;

    @GetMapping("all")
    public ResponseEntity<List<EmployeeDto>> findAll() {
        List<Employee> list = service.findAll();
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
        Employee saved = service.save(converter.toEntity(dto));
        if (saved == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<EmployeeDto> update(@RequestBody EmployeeDto dto) {
        Employee updated = service.update(converter.toEntity(dto));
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
}
