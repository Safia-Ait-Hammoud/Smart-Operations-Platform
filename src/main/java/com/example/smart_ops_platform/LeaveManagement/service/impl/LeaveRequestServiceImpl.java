package com.example.smart_ops_platform.LeaveManagement.service.impl;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import com.example.smart_ops_platform.LeaveManagement.controller.converter.LeaveRequestConverter;
import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import com.example.smart_ops_platform.LeaveManagement.repository.LeaveRequestRepository;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveRequestServiceImpl implements LeaveRequestService {
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Override
    public List<LeaveRequestDto> findAll() {
        return leaveRequestRepository.findAll().stream()
                .map(LeaveRequestConverter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public LeaveRequestDto create(LeaveRequestDto dto) {
        LeaveRequest entity = new LeaveRequest();
        entity.setType(dto.getType());
        entity.setStatus(dto.getStatus());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setReason(dto.getReason());
        LeaveRequest saved = leaveRequestRepository.save(entity);
        return LeaveRequestConverter.toDto(saved);
    }
}
