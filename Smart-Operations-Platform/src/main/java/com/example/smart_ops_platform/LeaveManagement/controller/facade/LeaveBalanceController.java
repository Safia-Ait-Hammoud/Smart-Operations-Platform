package com.example.smart_ops_platform.LeaveManagement.controller.facade;

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveBalanceDto;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveBalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leave-balances")
public class LeaveBalanceController {
    @Autowired
    private LeaveBalanceService leaveBalanceService;

    @GetMapping
    public ResponseEntity<List<LeaveBalanceDto>> getAll() {
        List<LeaveBalanceDto> balances = leaveBalanceService.findAll();
        if (balances.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(balances);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveBalanceDto> findById(@PathVariable Long id) {
        LeaveBalanceDto dto = leaveBalanceService.findById(id);
        if (dto == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<LeaveBalanceDto> create(@RequestBody LeaveBalanceDto dto) {
        LeaveBalanceDto created = leaveBalanceService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeaveBalanceDto> update(@PathVariable Long id, @RequestBody LeaveBalanceDto dto) {
        dto.setId(id);
        LeaveBalanceDto updated = leaveBalanceService.update(dto);
        if (updated == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = leaveBalanceService.deleteById(id);
        if (result > 0)
            return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }
}
