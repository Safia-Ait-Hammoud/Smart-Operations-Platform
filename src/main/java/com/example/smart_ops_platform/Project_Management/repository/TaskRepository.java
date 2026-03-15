package com.example.smart_ops_platform.Project_Management.repository;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssignedToId(Long employeeId);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);
    int deleteByProjectId(Long projectId);
}