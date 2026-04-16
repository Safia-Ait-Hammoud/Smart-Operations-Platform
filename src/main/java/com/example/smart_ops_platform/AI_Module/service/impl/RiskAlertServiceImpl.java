package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.AI_Module.repository.RiskAlertRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.RiskAlertService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskAlertServiceImpl implements RiskAlertService {

    private final RiskAlertRepository repository;

    public RiskAlertServiceImpl(RiskAlertRepository repository) {
        this.repository = repository;
    }

    @Override
    public RiskAlert save(RiskAlert alert) {
        return repository.save(alert);
    }

    @Override
    public List<RiskAlert> findByEmployee(Employee employee) {
        return repository.findByEmployee(employee);
    }

    @Override
    public List<RiskAlert> findUnresolvedByEmployee(Employee employee) {
        return repository.findByEmployeeAndIsResolvedFalse(employee);
    }

    @Override
    public List<RiskAlert> findAllUnresolved() {
        return repository.findByIsResolvedFalse();
    }

    @Override
    public RiskAlert resolve(Long id) {
        RiskAlert alert = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("RiskAlert not found"));

        alert.resolve();
        return repository.save(alert);
    }
}