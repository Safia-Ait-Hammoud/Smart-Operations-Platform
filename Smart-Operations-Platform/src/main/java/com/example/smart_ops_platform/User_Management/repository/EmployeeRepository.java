package com.example.smart_ops_platform.User_Management.repository;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Employee findByJobTitle(String jobTitle);
    List<Employee> findByDepartmentId(Long departmentId);


    // Count employees in projects managed by this manager
    @Query("SELECT COUNT(DISTINCT t.assignedTo) FROM Task t WHERE t.project.manager.id = :managerId")
    long countByManagerId(@Param("managerId") Long managerId);
    // Find employees by manager ID through project tasks
    @Query("SELECT DISTINCT e FROM Employee e " +
            "JOIN e.tasks t " +
            "JOIN t.project p " +
            "WHERE p.manager.id = :managerId")
    List<Employee> findTeamByManagerId(@Param("managerId") Long managerId);
}

