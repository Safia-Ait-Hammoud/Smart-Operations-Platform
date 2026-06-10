package com.example.smart_ops_platform.Project_Management.repository;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssignedToId(Long employeeId);
    List<Task> findByStatus(TaskStatus status);
    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);
    int deleteByProjectId(Long projectId);
    long countByStatus(TaskStatus status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedTo.id = :employeeId")
    long countByAssignedTo(@Param("employeeId") Long employeeId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedTo.id = :employeeId AND t.status = :status")
    long countByAssignedToAndStatus(
            @Param("employeeId") Long employeeId,
            @Param("status") TaskStatus status
    );

    // ── Manager queries (unchanged, already correct) ─────────────────────────

    @Query("SELECT COUNT(t) FROM Task t WHERE t.project.manager.id = :managerId")
    long countByProjectManagerId(@Param("managerId") Long managerId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.project.manager.id = :managerId AND t.status = :status")
    long countByProjectManagerIdAndStatus(
            @Param("managerId") Long managerId,
            @Param("status") TaskStatus status
    );
    List<Task> findByAssignedToIdAndDueDateBetween(
            Long employeeId, LocalDate start, LocalDate end);

}