package com.example.smart_ops_platform.AI_Module.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.example.smart_ops_platform.AI_Module.bean.RiskAlert;
import com.example.smart_ops_platform.AI_Module.controller.converter.RiskAlertConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.RiskAlertDTO;
import com.example.smart_ops_platform.AI_Module.repository.RiskAlertRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.RiskAlertService;
import com.example.smart_ops_platform.User_Management.bean.Employee;

@Service
public class RiskAlertServiceImpl implements RiskAlertService {

    private final RiskAlertRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private RiskAlertConverter converter;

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
    public List<RiskAlertDTO> findAllUnresolved() {
        return repository.findByIsResolvedFalse().stream()
                .map(converter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public RiskAlert resolve(Long id) {
        RiskAlert alert = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("RiskAlert not found"));

        alert.resolve();
        return repository.save(alert);
    }

    @Override
    public List<RiskAlertDTO> findAll() {
        return repository.findAll().stream()
                .map(converter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public RiskAlertDTO findById(Long id) {
        return repository.findById(id)
                .map(converter::toDto)
                .orElse(null);
    }

    @Override
    public RiskAlertDTO update(RiskAlertDTO dto) {
        if (repository.findById(dto.getId()).isEmpty())
            return null;
        RiskAlert entity = repository.findById(dto.getId()).get();
        if (dto.getRiskLevel() != null)
            entity.setRiskLevel(dto.getRiskLevel());
        if (dto.getRiskType() != null)
            entity.setRiskType(dto.getRiskType());
        if (dto.getDescription() != null)
            entity.setDescription(dto.getDescription());
        if (dto.getIsResolved() != null)
            entity.setResolved(dto.getIsResolved());
        RiskAlert updated = repository.save(entity);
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

    @Override
    public RiskAlertDTO predictRisk(RiskAlertDTO dto) {
        String url = "http://localhost:8000/api/v1/risk-alert/predict";
        ResponseEntity<RiskAlertDTO> response = restTemplate.postForEntity(url, dto, RiskAlertDTO.class);
        return response.getBody();
    }

}