package com.example.smart_ops_platform.AI_Module.repository;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.bean_enums.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RiskAlertRepository extends JpaRepository<RiskAlert, Long> {

    List<RiskAlert> findByEmployee(Employee employee);

    List<RiskAlert> findByEmployeeAndIsResolvedFalse(Employee employee);

    List<RiskAlert> findByRiskLevel(RiskLevel riskLevel);

    List<RiskAlert> findByIsResolvedFalse();

}