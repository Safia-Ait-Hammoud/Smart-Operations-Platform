package com.example.smart_ops_platform.AI_Module.repository;

import com.example.smart_ops_platform.AI_Module.bean.AIRecommendation;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIRecommendationRepository extends JpaRepository<AIRecommendation, Long> {

    List<AIRecommendation> findByTask(Task task);

    List<AIRecommendation> findByEmployee(Employee employee);

    List<AIRecommendation> findByTaskOrderByScoreDesc(Task task);
    void deleteByTaskId(Long taskId);


}