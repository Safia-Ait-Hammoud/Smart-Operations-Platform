package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.bean.AIRecommendation;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.AI_Module.repository.AIRecommendationRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.AIRecommendationService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class AIRecommendationServiceImpl implements AIRecommendationService {

    private final AIRecommendationRepository repository;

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
}