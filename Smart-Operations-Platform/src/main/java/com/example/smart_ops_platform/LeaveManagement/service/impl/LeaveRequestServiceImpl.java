package com.example.smart_ops_platform.LeaveManagement.service.impl;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import com.example.smart_ops_platform.LeaveManagement.controller.converter.LeaveRequestConverter;
import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveRequestDto;
import com.example.smart_ops_platform.LeaveManagement.repository.LeaveRequestRepository;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveRequestServiceImpl implements LeaveRequestService {
    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<LeaveRequestDto> findAll() {
        return leaveRequestRepository.findAll().stream()
                .map(LeaveRequestConverter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public LeaveRequestDto findById(Long id) {
        return leaveRequestRepository.findById(id)
                .map(LeaveRequestConverter::toDto)
                .orElse(null);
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
    @Transactional
    public void deleteByUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            leaveRequestRepository.deleteByEmployee(user);
            leaveRequestRepository.deleteByManager(user);
        }
    }
}
