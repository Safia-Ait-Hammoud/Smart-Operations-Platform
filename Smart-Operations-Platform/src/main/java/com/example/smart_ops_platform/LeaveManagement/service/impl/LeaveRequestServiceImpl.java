package com.example.smart_ops_platform.LeaveManagement.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import com.example.smart_ops_platform.LeaveManagement.controller.converter.LeaveRequestConverter;
import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import com.example.smart_ops_platform.LeaveManagement.repository.LeaveRequestRepository;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;
import com.example.smart_ops_platform.bean_enums.LeaveStatus;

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

    @Override
    public LeaveRequestDto update(LeaveRequestDto dto) {
        if (leaveRequestRepository.findById(dto.getId()).isEmpty())
            return null;
        LeaveRequest entity = leaveRequestRepository.findById(dto.getId()).get();
        if (dto.getType() != null)
            entity.setType(dto.getType());
        if (dto.getStatus() != null)
            entity.setStatus(dto.getStatus());
        if (dto.getStartDate() != null)
            entity.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null)
            entity.setEndDate(dto.getEndDate());
        if (dto.getReason() != null)
            entity.setReason(dto.getReason());
        if (dto.getManagerComment() != null)
            entity.setManagerComment(dto.getManagerComment());
        if (dto.getHrComment() != null)
            entity.setHrComment(dto.getHrComment());
        LeaveRequest updated = leaveRequestRepository.save(entity);
        return LeaveRequestConverter.toDto(updated);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (leaveRequestRepository.findById(id).isEmpty())
            return -1;
        leaveRequestRepository.deleteById(id);
        return 1;
    }
    @Override
    public List<LeaveRequestDto> findByEmployeeId(String employeeId) {
    return leaveRequestRepository.findByEmployeeId(employeeId)
            .stream()
            .map(LeaveRequestConverter::toDto)
            .toList();
}
    @Override
    public List<LeaveRequestDto> getLeavesByManager(String managerId) {
        return leaveRequestRepository.findByManagerId(managerId)
                .stream()
                .map(LeaveRequestConverter::toDto)
                .collect(Collectors.toList());
    }
    @Override
    public void approveLeave(Long id) {
        LeaveStatus status = LeaveStatus.APPROVED_MANAGER;
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Leave request not found"));
        leaveRequest.setStatus(status);
        leaveRequestRepository.save(leaveRequest);  
    }
     @Override
    public void rejectLeave(Long id) {
        LeaveStatus status = LeaveStatus.REJECTED;
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Leave request not found"));
        leaveRequest.setStatus(status);
        leaveRequestRepository.save(leaveRequest);  
    }
        @Override
    public void addManagerComment(Long id, String comment) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Leave request not found"));
        leaveRequest.setManagerComment(comment);    
        leaveRequestRepository.save(leaveRequest);
    }
    @Override
    public List<LeaveRequestDto> getManagerApprovedLeaves() {
        return leaveRequestRepository.findAll().stream()
                .filter(lr -> lr.getStatus() == LeaveStatus.APPROVED_MANAGER)
                .map(LeaveRequestConverter::toDto)
                .collect(Collectors.toList()); 
    }
    @Override
    public void approveHR(Long id) {
        LeaveStatus status = LeaveStatus.APPROVED_HR;
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Leave request not found"));
        leaveRequest.setStatus(status);
        leaveRequestRepository.save(leaveRequest);}
        @Override
    public void rejectHR(Long id) {
        LeaveStatus status = LeaveStatus.REJECTED;
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Leave request not found"));
        leaveRequest.setStatus(status);
        leaveRequestRepository.save(leaveRequest);}
        @Override
    public void addHRComment(Long id, String comment) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Leave request not found"));
        leaveRequest.setHrComment(comment);    
        leaveRequestRepository.save(leaveRequest);}
    @Override
    public List<LeaveRequestDto> findByStatusIn(List<String> statuses) {
        return leaveRequestRepository.findAll().stream()
                .filter(lr -> statuses.contains(lr.getStatus().name()))
                .map(LeaveRequestConverter::toDto)
                .collect(Collectors.toList());}
}
