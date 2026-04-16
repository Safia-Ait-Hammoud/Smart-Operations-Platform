package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.bean.AIRecommendation;
import com.example.smart_ops_platform.AI_Module.controller.converter.AIRecommendationConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.AIRecommendationDTO;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.AI_Module.repository.AIRecommendationRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.AIRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AIRecommendationServiceImpl implements AIRecommendationService {

    private final AIRecommendationRepository repository;

    @Autowired
    private AIRecommendationConverter converter;

    public AIRecommendationServiceImpl(AIRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public AIRecommendation save(AIRecommendation recommendation) {
        return repository.save(recommendation);
    }

    @Override
    public List<AIRecommendation> findByTask(Task task) {
        return repository.findByTask(task);
    }

    @Override
    public List<AIRecommendation> getRankedRecommendations(Task task) {
        return repository.findByTaskOrderByScoreDesc(task);
    }

    @Override
    public List<AIRecommendationDTO> findAll() {
        return repository.findAll().stream()
                .map(converter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public AIRecommendationDTO findById(Long id) {
        return repository.findById(id)
                .map(converter::toDto)
                .orElse(null);
    }

    @Override
    public AIRecommendationDTO update(AIRecommendationDTO dto) {
        if (repository.findById(dto.getId()).isEmpty())
            return null;
        AIRecommendation entity = repository.findById(dto.getId()).get();
        if (dto.getScore() != null)
            entity.setScore(dto.getScore());
        if (dto.getSkillMatchScore() != null)
            entity.setSkillMatchScore(dto.getSkillMatchScore());
        if (dto.getWorkloadScore() != null)
            entity.setWorkloadScore(dto.getWorkloadScore());
        if (dto.getPerformanceScore() != null)
            entity.setPerformanceScore(dto.getPerformanceScore());
        if (dto.getIsAccepted() != null)
            entity.setAccepted(dto.getIsAccepted());
        AIRecommendation updated = repository.save(entity);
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