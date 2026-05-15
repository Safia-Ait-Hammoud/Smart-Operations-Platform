package com.example.smart_ops_platform.User_Management.service.impl;

import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveBalanceService;
import com.example.smart_ops_platform.LeaveManagement.service.facade.LeaveRequestService;
import com.example.smart_ops_platform.Project_Management.bean.Project;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.repository.ProjectRepository;
import com.example.smart_ops_platform.Project_Management.service.facade.TaskService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import com.example.smart_ops_platform.User_Management.repository.UserRepository;
import com.example.smart_ops_platform.User_Management.service.facade.EmployeeService;
import com.example.smart_ops_platform.User_Management.service.facade.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private EmployeeRepository repository;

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
            existingUser.setActive(incomingUser.getActive());
            userService.update(existingUser);
            employee.setUser(existingUser);
        }
        return repository.save(employee);
    }

    @Transactional
    public int deleteById(Long id) {
        Employee employee = repository.findById(id).orElse(null);
        if (employee == null) {
            return -1;
        }

        Long userId = (employee.getUser() != null) ? employee.getUser().getId() : null;

        if (employee.getTasks() != null) {
            for (Task task : employee.getTasks()) {
                task.setAssignedTo(null);
                taskService.save(task);
            }
            employee.getTasks().clear();
        }


        if (employee.getSkills() != null) {
            employee.getSkills().clear();
        }

        if (employee.getUser() != null && employee.getUser().getId() != null) {
            leaveRequestService.deleteByUser(employee.getUser().getId());
            leaveBalanceService.deleteByUser(employee.getUser().getId());
        }


        employee.setDepartment(null);
        repository.save(employee);

        List<Project> managedProjects = projectRepository.findByManagerId(employee.getUser().getId());
        for (Project project : managedProjects) {
            project.setManager(null);
            projectRepository.save(project);
        }

        repository.deleteById(id);

        if (employee.getUser() != null && employee.getUser().getId() != null) {
            userService.deleteById(employee.getUser().getId());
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
}
