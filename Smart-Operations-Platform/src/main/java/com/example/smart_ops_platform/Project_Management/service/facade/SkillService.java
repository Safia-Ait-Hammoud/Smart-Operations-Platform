package com.example.smart_ops_platform.Project_Management.service.facade;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

public interface SkillService {
    List<Skill> findAll();
    Skill findById(Long id);
    Skill findByName(String name);
    Skill save(Skill skill);
    Skill update(Skill skill);
    int deleteById(Long id);
    List<Skill> findByCategory(String category);
}
