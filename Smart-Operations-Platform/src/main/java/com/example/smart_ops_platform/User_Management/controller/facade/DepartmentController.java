package com.example.smart_ops_platform.User_Management.controller.facade;

import com.example.smart_ops_platform.User_Management.bean.Department;
import com.example.smart_ops_platform.User_Management.controller.converter.DepartmentConverter;
import com.example.smart_ops_platform.User_Management.controller.dto.DepartmentDto;
import com.example.smart_ops_platform.User_Management.service.facade.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/department/")
public class DepartmentController {
    @Autowired
    private DepartmentService service;
    @Autowired
    private DepartmentConverter converter;

    @GetMapping("all")
    public ResponseEntity<List<DepartmentDto>> findAll() {
        List<Department> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("id/{id}")
    public ResponseEntity<DepartmentDto> findById(@PathVariable Long id) {
        Department d = service.findById(id);
        if (d == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(d));
    }

    @PostMapping("add")
    public ResponseEntity<DepartmentDto> save(@RequestBody DepartmentDto dto) {
        Department saved = service.save(converter.toEntity(dto));
        if (saved == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<DepartmentDto> update(@RequestBody DepartmentDto dto) {
        Department updated = service.update(converter.toEntity(dto));
        if (updated == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(converter.toDto(updated));
    }

    @DeleteMapping("id/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = service.deleteById(id);
        if (result == -2)
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
        if (result > 0)
            return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }
}
