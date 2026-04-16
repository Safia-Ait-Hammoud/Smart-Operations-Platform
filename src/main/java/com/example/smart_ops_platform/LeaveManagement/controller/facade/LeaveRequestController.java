package com.example.smart_ops_platform.LeaveManagement.controller.facade;

import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {
    @Autowired
    private LeaveRequestService leaveRequestService;

    @GetMapping
    public List<LeaveRequestDto> getAll() {
        return leaveRequestService.findAll();
    }

    @PostMapping
    public LeaveRequestDto create(@RequestBody LeaveRequestDto dto) {
        return leaveRequestService.create(dto);
    }

    // Add more endpoints as needed
}
