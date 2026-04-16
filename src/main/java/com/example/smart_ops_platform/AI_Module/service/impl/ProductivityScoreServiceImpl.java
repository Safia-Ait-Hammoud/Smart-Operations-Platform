package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.AI_Module.controller.converter.ProductivityScoreConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.AI_Module.repository.ProductivityScoreRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.ProductivityScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductivityScoreServiceImpl implements ProductivityScoreService {

    private final ProductivityScoreRepository repository;

    @Autowired
    private ProductivityScoreConverter converter;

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
                employee, start, end);
    }

    @Override
    public List<ProductivityScoreDTO> findAll() {
        return repository.findAll().stream()
                .map(converter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ProductivityScoreDTO findById(Long id) {
        return repository.findById(id)
                .map(converter::toDto)
                .orElse(null);
    }

    @Override
    public ProductivityScoreDTO update(ProductivityScoreDTO dto) {
        if (repository.findById(dto.getId()).isEmpty())
            return null;
        ProductivityScore entity = repository.findById(dto.getId()).get();
        if (dto.getScore() != null)
            entity.setScore(dto.getScore());
        if (dto.getPeriodStart() != null)
            entity.setPeriodStart(dto.getPeriodStart());
        if (dto.getPeriodEnd() != null)
            entity.setPeriodEnd(dto.getPeriodEnd());
        ProductivityScore updated = repository.save(entity);
        return converter.toDto(updated);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).isEmpty())
            return -1;
        repository.deleteById(id);
        return 1;
    }
}