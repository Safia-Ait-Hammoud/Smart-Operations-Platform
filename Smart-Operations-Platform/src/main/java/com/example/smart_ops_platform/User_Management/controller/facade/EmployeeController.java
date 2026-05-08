package com.example.smart_ops_platform.User_Management.controller.facade;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.bean.Department;
import com.example.smart_ops_platform.User_Management.controller.converter.EmployeeConverter;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import com.example.smart_ops_platform.User_Management.service.facade.DepartmentService;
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
    @Autowired
    private UserService userService;
    @Autowired
    private DepartmentService departmentService;

    @GetMapping("all")
    public ResponseEntity<List<EmployeeDto>> findAll() {
        List<Employee> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("department/{departmentId}")
    public ResponseEntity<List<EmployeeDto>> findByDepartment(@PathVariable Long departmentId) {
        List<Employee> list = service.findByDepartmentId(departmentId);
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
        Employee entity = converter.toEntity(dto);

        // Fetch and set the User entity
        if (dto.getUserId() != null) {
            User user = userService.findById(dto.getUserId());
            entity.setUser(user);
        }

        // Fetch and set the Department entity
        if (dto.getDepartmentId() != null) {
            Department department = departmentService.findById(dto.getDepartmentId());
            entity.setDepartment(department);
        }

        Employee saved = service.save(entity);
        if (saved == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<EmployeeDto> update(@RequestBody EmployeeDto dto) {
        Employee entity = converter.toEntity(dto);

        // Fetch and set the User entity
        if (dto.getUserId() != null) {
            User user = userService.findById(dto.getUserId());
            entity.setUser(user);
        }

        // Fetch and set the Department entity
        if (dto.getDepartmentId() != null) {
            Department department = departmentService.findById(dto.getDepartmentId());
            entity.setDepartment(department);
        }

        Employee updated = service.update(entity);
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
