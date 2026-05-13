package com.example.smart_ops_platform.Project_Management.repository;
import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.bean_enums.Priority;
import com.example.smart_ops_platform.bean_enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Project findByName(String name);
    List<Project> findByStatus(ProjectStatus status);
    List<Project> findByPriority(Priority priority);
    List<Project> findByStartDateBetween(LocalDate start, LocalDate end);
    int deleteByName(String name);
    long countByManagerId(Long managerId);
    // Projects managed by a specific manager
    List<Project> findByManagerId(Long managerId);

    // Projects where a specific employee has at least one task
    @Query("SELECT DISTINCT t.project FROM Task t WHERE t.assignedTo.id = :employeeId")
    List<Project> findByEmployeeId(@Param("employeeId") Long employeeId);

    @Query("SELECT COUNT(DISTINCT t.project) FROM Task t WHERE t.assignedTo.id = :employeeId")
    long countByEmployeeId(@Param("employeeId") Long employeeId);
}
