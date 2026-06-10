package com.example.smart_ops_platform.AI_Module.service.facade;

import java.util.List;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.AI_Module.controller.dto.RiskAlertDTO;
import com.example.smart_ops_platform.User_Management.bean.Employee;

public interface RiskAlertService {

    RiskAlert save(RiskAlert alert);

    List<RiskAlert> findByEmployee(Employee employee);

    List<RiskAlert> findUnresolvedByEmployee(Employee employee);

    List<RiskAlertDTO> findAllUnresolved();

    RiskAlert resolve(Long id);

    List<RiskAlertDTO> findAll();

    RiskAlertDTO findById(Long id);

    RiskAlertDTO update(RiskAlertDTO dto);

    int deleteById(Long id);

    RiskAlertDTO predictRisk(RiskAlertDTO dto);

}