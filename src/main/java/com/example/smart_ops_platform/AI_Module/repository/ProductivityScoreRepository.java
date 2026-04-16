package com.example.smart_ops_platform.AI_Module.repository;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProductivityScoreRepository extends JpaRepository<ProductivityScore, Long> {

    List<ProductivityScore> findByEmployee(Employee employee);

    List<ProductivityScore> findByEmployeeAndPeriodStartGreaterThanEqualAndPeriodEndLessThanEqual(
            Employee employee,
            LocalDate start,
            LocalDate end);

}