package com.example.smart_ops_platform.AI_Module.service.facade;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.User_Management.bean.Employee;

import java.time.LocalDate;
import java.util.List;

public interface ProductivityScoreService {

    ProductivityScore save(ProductivityScore score);

    List<ProductivityScore> findByEmployee(Employee employee);

    List<ProductivityScore> findByEmployeeAndPeriod(Employee employee, LocalDate start, LocalDate end);

    List<ProductivityScoreDTO> findAll();

    ProductivityScoreDTO findById(Long id);

    ProductivityScoreDTO update(ProductivityScoreDTO dto);

    int deleteById(Long id);
    ProductivityScoreDTO computeAndSave(Long employeeId,
                                        LocalDate periodStart,
                                        LocalDate periodEnd) throws Exception;

    List<ProductivityScoreDTO> getAllByEmployee(Long employeeId);

    ProductivityScoreDTO getLatestByEmployee(Long employeeId);

    List<ProductivityScoreDTO> getAll();
}