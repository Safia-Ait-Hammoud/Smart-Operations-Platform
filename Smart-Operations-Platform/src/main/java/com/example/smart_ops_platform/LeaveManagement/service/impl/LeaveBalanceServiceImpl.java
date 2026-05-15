package com.example.smart_ops_platform.LeaveManagement.service.impl;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveBalance;
import com.example.smart_ops_platform.LeaveManagement.controller.converter.LeaveBalanceConverter;
import com.example.smart_ops_platform.LeaveManagement.controller.dto.LeaveBalanceDto;
import com.example.smart_ops_platform.LeaveManagement.repository.LeaveBalanceRepository;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveBalanceService;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveBalanceServiceImpl implements LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserRepository userRepository;

    public LeaveBalanceServiceImpl(LeaveBalanceRepository leaveBalanceRepository,
                                   UserRepository userRepository) {
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<LeaveBalanceDto> findAll() {
        return leaveBalanceRepository.findAll().stream()
                .map(LeaveBalanceConverter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public LeaveBalanceDto findById(Long id) {
        return leaveBalanceRepository.findById(id)
                .map(LeaveBalanceConverter::toDto)
                .orElse(null);
    }

    @Override
    public LeaveBalanceDto create(LeaveBalanceDto dto) {
        LeaveBalance entity = new LeaveBalance();
        entity.setYear(dto.getYear());
        entity.setTotalAnnualDays(dto.getTotalAnnualDays());
        entity.setUsedDays(dto.getUsedDays() != null ? dto.getUsedDays() : 0);
        entity.setBalanceStartDays(dto.getBalanceStartDays() != null ? dto.getBalanceStartDays() : 0);
        entity.setUsedSickDays(dto.getUsedSickDays() != null ? dto.getUsedSickDays() : 0);
        if (dto.getEmployeeId() != null) {
            entity.setEmployee(userRepository.findById(dto.getEmployeeId()).orElse(null));
        }
        LeaveBalance saved = leaveBalanceRepository.save(entity);
        return LeaveBalanceConverter.toDto(saved);
    }

    @Override
    public LeaveBalanceDto update(LeaveBalanceDto dto) {
        if (leaveBalanceRepository.findById(dto.getId()).isEmpty())
            return null;
        LeaveBalance entity = leaveBalanceRepository.findById(dto.getId()).get();
        if (dto.getYear() != null)
            entity.setYear(dto.getYear());
        if (dto.getTotalAnnualDays() != null)
            entity.setTotalAnnualDays(dto.getTotalAnnualDays());
        if (dto.getUsedDays() != null)
            entity.setUsedDays(dto.getUsedDays());
        if (dto.getBalanceStartDays() != null)
            entity.setBalanceStartDays(dto.getBalanceStartDays());
        if (dto.getUsedSickDays() != null)
            entity.setUsedSickDays(dto.getUsedSickDays());
        LeaveBalance updated = leaveBalanceRepository.save(entity);
        return LeaveBalanceConverter.toDto(updated);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (leaveBalanceRepository.findById(id).isEmpty())
            return -1;
        leaveBalanceRepository.deleteById(id);
        return 1;
    }

    @Override
    @Transactional
    public  void deleteByUser(Long userId){
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            leaveBalanceRepository.deleteByEmployee(user);
        }
    }
}
