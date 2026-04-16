package com.example.smart_ops_platform.AI_Module.service.facade;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.User_Management.bean.Employee;

import java.util.List;

public interface RiskAlertService {

    RiskAlert save(RiskAlert alert);

    List<RiskAlert> findByEmployee(Employee employee);

    List<RiskAlert> findUnresolvedByEmployee(Employee employee);

    List<RiskAlert> findAllUnresolved();

    RiskAlert resolve(Long id);
}