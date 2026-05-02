package com.example.smart_ops_platform.Project_Management.repository;

import com.example.smart_ops_platform.Project_Management.bean.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    Skill findByName(String name);
    List<Skill> findByCategory(String category);
}
