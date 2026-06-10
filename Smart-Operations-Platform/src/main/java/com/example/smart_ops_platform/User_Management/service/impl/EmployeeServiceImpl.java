package com.example.smart_ops_platform.User_Management.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveBalanceService;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;
import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.repository.ProjectRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.TaskService;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.controller.converter.EmployeeConverter;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import com.example.smart_ops_platform.User_Management.controller.dto.EmployeeDto;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository repository;
    @Autowired
    private EmployeeConverter employeeConverter;
    @Autowired
    private UserService userService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private LeaveBalanceService leaveBalanceService;

    @Autowired
    private LeaveRequestService leaveRequestService;

    @Autowired
    private ProjectRepository projectRepository;

    @Override
    public List<Employee> findAll() {
        return repository.findAll();
    }

    @Override
    public Employee findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Employee save(Employee employee) {
        User saved= userService.save(employee.getUser());
        if (saved != null) {
            return repository.save(employee);
        }
        return null;
    }

    @Override
    @Transactional
    public Employee update(Employee employee) {
        Employee existing = repository.findById(employee.getId()).orElse(null);
        if (existing == null) return null;

        if (employee.getUser() != null) {
            User existingUser = existing.getUser();
            User incomingUser = employee.getUser();
            existingUser.setFirstName(incomingUser.getFirstName());
            existingUser.setLastName(incomingUser.getLastName());
            existingUser.setEmail(incomingUser.getEmail());
            existingUser.setRole(incomingUser.getRole());
            existingUser.setactive(incomingUser.getactive());
            userService.update(existingUser);
            employee.setUser(existingUser);
        }
        return repository.save(employee);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {

        Employee employee = repository.findById(id).orElse(null);

        if (employee == null) {
            return -1;
        }

        Long userId = employee.getUser() != null
                ? employee.getUser().getId()
                : null;

        // Unassign tasks
        if (employee.getTasks() != null) {
            for (Task task : employee.getTasks()) {
                task.setAssignedTo(null);
                taskService.save(task);
            }
        }

        // Remove manager from subordinates
        List<Employee> teamMembers =
                repository.findByManagerId(employee.getId());

        for (Employee member : teamMembers) {
            member.setManager(null);
        }

        // Remove project manager references
        List<Project> projects =
                projectRepository.findByManagerId(employee.getId());

        for (Project project : projects) {
            project.setManager(null);
        }

        // Remove skills relation
        if (employee.getSkills() != null) {
            employee.getSkills().clear();
        }

        employee.setDepartment(null);

        repository.save(employee);

        if (userId != null) {
            leaveRequestService.deleteByUser(userId);
            leaveBalanceService.deleteByUser(userId);
        }

        repository.delete(employee);

        if (userId != null) {
            userService.deleteById(userId);
        }

        return 1;
    }
    @Override
    public List<Employee> findByDepartmentId(Long departmentId) {
        return repository.findByDepartmentId(departmentId);
    }
    @Override
    public Employee findByJobTitle(String jobTitle) {
        return repository.findByJobTitle(jobTitle);
    }

    @Override
    public List<Employee> findTeamByManagerId(Long managerId) {
        return repository.findTeamByManagerId(managerId);
    }

    @Override
    public Long getManagerId(Long employeeId) {
        Employee employee = repository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getManager() == null) {
            return null;
        }
        return employee.getManager().getId();
    }

    @Override
    public List<EmployeeDto> getManagedEmployees(Long managerId) {
        List<Employee> employees = repository.findByManagerId(managerId);
        return employeeConverter.toDtos(employees);
    }


}