package com.example.smart_ops_platform.AI_Module.repository;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductivityScoreRepository extends JpaRepository<ProductivityScore, Long> {

    List<ProductivityScore> findByEmployee(Employee employee);

    List<ProductivityScore> findByEmployeeAndPeriodStartGreaterThanEqualAndPeriodEndLessThanEqual(
            Employee employee,
            LocalDate start,
            LocalDate end);
    List<ProductivityScore> findByEmployeeId(Long employeeId);

    Optional<ProductivityScore> findTopByEmployeeIdOrderByPeriodEndDesc(Long employeeId);

    Optional<ProductivityScore> findByEmployeeIdAndPeriodStartAndPeriodEnd(
            Long employeeId, LocalDate periodStart, LocalDate periodEnd);

}