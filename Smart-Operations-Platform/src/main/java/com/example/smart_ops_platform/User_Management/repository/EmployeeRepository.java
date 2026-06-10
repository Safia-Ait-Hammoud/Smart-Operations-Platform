package com.example.smart_ops_platform.User_Management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.smart_ops_platform.User_Management.bean.Employee;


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
    @Query("SELECT e.manager.id FROM Employee e WHERE e.id = :employeeId")
    Long findManagerIdByEmployeeId(@Param("employeeId") Long employeeId);
    List<Employee> findByManagerId(Long managerId);
    Optional<Employee> findByUser_Email(String email);
    Optional<Employee> findByUserId(Long userId);

}
