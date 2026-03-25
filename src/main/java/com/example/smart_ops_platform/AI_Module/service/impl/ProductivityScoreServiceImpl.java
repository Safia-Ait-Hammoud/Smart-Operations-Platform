package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.AI_Module.bean.Employee;
import com.example.smart_ops_platform.AI_Module.repository.ProductivityScoreRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.ProductivityScoreService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProductivityScoreServiceImpl implements ProductivityScoreService {

    private final ProductivityScoreRepository repository;

    public ProductivityScoreServiceImpl(ProductivityScoreRepository repository) {
        this.repository = repository;
    }

    @Override
    public ProductivityScore save(ProductivityScore score) {
        return repository.save(score);
    }

    @Override
    public List<ProductivityScore> findByEmployee(Employee employee) {
        return repository.findByEmployee(employee);
    }

    @Override
    public List<ProductivityScore> findByEmployeeAndPeriod(Employee employee, LocalDate start, LocalDate end) {
        return repository.findByEmployeeAndPeriodStartGreaterThanEqualAndPeriodEndLessThanEqual(
                employee, start, end
        );
    }
}