package com.example.smart_ops_platform.Project_Management.controller.facade;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.controller.converter.SkillConverter;
import com.example.smart_ops_platform.Project_Management.controller.dto.SkillDto;
import com.example.smart_ops_platform.Project_Management.service.facade.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("api/skill/")
public class SkillController {

    @Autowired private SkillService service;
    @Autowired private SkillConverter converter;

    @GetMapping("all")
    public ResponseEntity<List<SkillDto>> findAll() {
        List<Skill> list = service.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @GetMapping("id/{id}")
    public ResponseEntity<SkillDto> findById(@PathVariable Long id) {
        Skill s = service.findById(id);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(s));
    }

    @GetMapping("name/{name}")
    public ResponseEntity<SkillDto> findByName(@PathVariable String name) {
        Skill s = service.findByName(name);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(converter.toDto(s));
    }

    @GetMapping("category/{category}")
    public ResponseEntity<List<SkillDto>> findByCategory(@PathVariable String category) {
        List<Skill> list = service.findByCategory(category);
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(converter.toDtos(list));
    }

    @PostMapping("add")
    public ResponseEntity<SkillDto> save(@RequestBody SkillDto dto) {
        Skill saved = service.save(converter.toEntity(dto));
        if (saved == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(converter.toDto(saved));
    }

    @PutMapping("update")
    public ResponseEntity<SkillDto> update(@RequestBody SkillDto dto) {
        Skill updated = service.update(converter.toEntity(dto));
        if (updated == null) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(converter.toDto(updated));
    }

    @DeleteMapping("id/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = service.deleteById(id);
        if (result > 0) return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }
}