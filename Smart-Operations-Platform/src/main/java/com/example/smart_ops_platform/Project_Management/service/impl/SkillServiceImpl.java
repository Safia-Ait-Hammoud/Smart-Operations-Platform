package com.example.smart_ops_platform.Project_Management.service.impl;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.repository.SkillRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.SkillService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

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
    @Transactional
    public int deleteById(Long id) {
        Skill skill = repository.findById(id).orElse(null);
        if (skill == null) return -1;

        // Supprimer les associations Employee ↔ Skill
        if (skill.getEmployees() != null) {
            for (Employee emp : skill.getEmployees()) {
                emp.getSkills().remove(skill);
            }
            skill.getEmployees().clear();
        }

        // Supprimer les associations Task ↔ Skill
        if (skill.getTasks() != null) {
            for (Task task : skill.getTasks()) {
                task.getRequiredSkills().remove(skill);
            }
            skill.getTasks().clear();
        }

        repository.delete(skill);
        return 1;
    }

    @Override
    public List<Skill> findByCategory(String category) {
        return repository.findByCategory(category);
    }
}
