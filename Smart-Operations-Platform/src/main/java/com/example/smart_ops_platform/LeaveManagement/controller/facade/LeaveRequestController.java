package com.example.smart_ops_platform.LeaveManagement.controller.facade;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {
    @Autowired
    private LeaveRequestService leaveRequestService;


    @GetMapping
    public ResponseEntity<List<LeaveRequestDto>> getAll() {
        List<LeaveRequestDto> list = leaveRequestService.findAll();
        if (list == null || list.isEmpty())
            return ResponseEntity.noContent().build();
        return ResponseEntity.ok(list);
    }


    @PostMapping
    public ResponseEntity<LeaveRequestDto> create(@RequestBody LeaveRequestDto dto) {
        LeaveRequestDto created = leaveRequestService.create(dto);
        if (created == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LeaveRequestDto> update(@PathVariable Long id, @RequestBody LeaveRequestDto dto) {
        dto.setId(id);
        LeaveRequestDto updated = leaveRequestService.update(dto);
        if (updated == null)
            return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> deleteById(@PathVariable Long id) {
        int result = leaveRequestService.deleteById(id);
        if (result > 0)
            return ResponseEntity.ok(result);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }
    @GetMapping("/{employeeId}")
        public ResponseEntity<List<LeaveRequestDto>> findByEmployeeId(@PathVariable String employeeId) {
        List<LeaveRequestDto> dto = leaveRequestService.findByEmployeeId(employeeId);

        if (dto.isEmpty()) {
          return ResponseEntity.ok(Collections.emptyList());
        }

     return ResponseEntity.ok(dto);
    }
     @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<LeaveRequestDto>> getByManager(@PathVariable String managerId) {
        return ResponseEntity.ok(leaveRequestService.getLeavesByManager(managerId));
    }
    @PutMapping("/{id}/approve")
    public ResponseEntity<Void> approve(@PathVariable Long id) {
        leaveRequestService.approveLeave(id);
        return ResponseEntity.ok().build();
    }
     @PutMapping("/{id}/reject")
    public ResponseEntity<Void> reject(@PathVariable Long id) {
        leaveRequestService.rejectLeave(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/{id}/comment")
    public ResponseEntity<Void> addManagerComment(
            @PathVariable Long id,
            @RequestBody String comment) {

        leaveRequestService.addManagerComment(id, comment);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/hr/pending")
    public ResponseEntity<List<LeaveRequestDto>> getForHR() {
        return ResponseEntity.ok(leaveRequestService.getManagerApprovedLeaves());
    }
    @PutMapping("/{id}/approve-hr")
    public ResponseEntity<Void> approveHR(@PathVariable Long id) {
        leaveRequestService.approveHR(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/{id}/reject-hr")
    public ResponseEntity<Void> rejectHR(@PathVariable Long id) {
        leaveRequestService.rejectHR(id);
        return ResponseEntity.ok().build();
    }
     @PutMapping("/{id}/commentHR")
    public ResponseEntity<Void> comment(@PathVariable Long id,
                                        @RequestBody String comment) {
        leaveRequestService.addHRComment(id, comment);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/hr/calendar")
public ResponseEntity<List<LeaveRequestDto>> getCalendarLeaves() {
    return ResponseEntity.ok(leaveRequestService.findByStatusIn(List.of("APPROVED_MANAGER","APPROVED_HR")));
}



}
