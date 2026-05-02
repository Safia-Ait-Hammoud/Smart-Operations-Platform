package com.example.smart_ops_platform.Project_Management.service.impl;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.repository.SkillRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SkillServiceImpl implements SkillService {

    @Autowired
    private SkillRepository repository;

    @Override
    public List<Skill> findAll() { return repository.findAll(); }

    @Override
    public Skill findById(Long id) { return repository.findById(id).orElse(null); }

    @Override
    public Skill findByName(String name) { return repository.findByName(name); }

    @Override
    public Skill save(Skill skill) {
        if (repository.findByName(skill.getName()) != null) return null;
        return repository.save(skill);
    }

    @Override
    public Skill update(Skill skill) {
        if (repository.findById(skill.getId()).orElse(null) == null) return null;
        return repository.save(skill);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).orElse(null) == null) return -1;
        repository.deleteById(id);
        return 1;
    }

    @Override
    public List<Skill> findByCategory(String category) {
        return repository.findByCategory(category);
    }
}
