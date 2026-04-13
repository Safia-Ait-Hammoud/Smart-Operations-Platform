package com.example.smart_ops_platform.User_Management.controller.facade;

import com.example.smart_ops_platform.User_Management.bean.user;
import com.example.smart_ops_platform.User_Management.controller.converter.UserConverter;
import com.example.smart_ops_platform.User_Management.controller.dto.UserDto;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/user/")
public class UserController {
    @Autowired
    private UserService service;
    @Autowired
    private UserConverter converter;

    @GetMapping("all")
    public ResponseEntity<List<UserDto>> findAll() {
        List<user> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("id/{id}")
    public ResponseEntity<UserDto> findById(@PathVariable Long id) {
        user u = service.findById(id);
        if (u == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(u));
    }

    @PostMapping("add")
    public ResponseEntity<UserDto> save(@RequestBody UserDto dto) {
        user saved = service.save(converter.toEntity(dto));
        if (saved == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<UserDto> update(@RequestBody UserDto dto) {
        user updated = service.update(converter.toEntity(dto));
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
