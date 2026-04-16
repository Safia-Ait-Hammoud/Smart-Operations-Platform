package com.example.smart_ops_platform.LeaveManagement.service.impl;

import com.example.smart_ops_platform.LeaveManagement.bean.LeaveBalance;
import com.example.smart_ops_platform.LeaveManagement.repository.LeaveBalanceRepository;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveBalanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LeaveBalanceServiceImpl implements LeaveBalanceService {
    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Override
    public List<LeaveBalance> findAll() {
        return leaveBalanceRepository.findAll();
    }
}
