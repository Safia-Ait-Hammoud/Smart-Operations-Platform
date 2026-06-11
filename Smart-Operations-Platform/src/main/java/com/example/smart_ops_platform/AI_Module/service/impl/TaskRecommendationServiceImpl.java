package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.controller.dto.*;
import com.example.smart_ops_platform.AI_Module.service.facade.TaskRecommendationService;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskRecommendationServiceImpl implements TaskRecommendationService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ai.service.url:http://localhost:8000}")
    private String aiServiceUrl;

    @Override
    public List<EmployeeRecommendationDTO> getTopRecommendations(RecommendationRequestDTO request) {

        // 1. Vérification required_skills
        if (request.getRequiredSkills() == null || request.getRequiredSkills().isEmpty()) {
            throw new IllegalArgumentException("Required skills cannot be empty");
        }

        // 2. Récupérer tous les employés
        List<Employee> employees = employeeRepository.findAll();

        // 3. Calculer days_until_due
        long daysUntilDue = ChronoUnit.DAYS.between(LocalDate.now(), request.getDueDate());

        List<EmployeeRecommendationDTO> results = new ArrayList<>();

        // 4. Pour chaque employé, appeler Python
        for (Employee employee : employees) {

            // Skills de l'employé
            List<String> employeeSkills = employee.getSkills()
                    .stream()
                    .map(skill -> skill.getName())
                    .collect(Collectors.toList());

            if (employeeSkills.isEmpty()) continue;

            // Calculer matching AVANT l'appel Python
            List<String> requiredLower = request.getRequiredSkills().stream()
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());

            List<String> matchingSkills = employeeSkills.stream()
                    .filter(s -> requiredLower.contains(s.toLowerCase()))
                    .collect(Collectors.toList());

            double skillMatchScore = (double) matchingSkills.size() / (double) request.getRequiredSkills().size();

            // Payload pour Python
            Map<String, Object> payload = new HashMap<>();
            payload.put("employee_id", employee.getId());
            payload.put("task_id", 0);
            payload.put("days_until_due", (double) daysUntilDue);
            payload.put("employee_skills", employeeSkills);
            payload.put("required_skills", request.getRequiredSkills());
            payload.put("experience_level", employee.getExperienceLevel().name());
            payload.put("workload_percent", employee.getCurrentWorkload() / 100.0);
            payload.put("on_time_delivery_rate", employee.getOnTimeRate() / 100.0);
            payload.put("tasks_completed", employee.getTasksCompleted());

            try {
                // Appel Python
                PythonPredictResponseDTO pythonResponse = restTemplate.postForObject(
                        aiServiceUrl + "/api/v1/predict",
                        payload,
                        PythonPredictResponseDTO.class
                );

                if (pythonResponse != null) {
                    EmployeeRecommendationDTO dto = new EmployeeRecommendationDTO();
                    dto.setEmployeeId(employee.getId());
                    dto.setFullName(employee.getUser().getFullName());
                    dto.setJobTitle(employee.getJobTitle());
                    dto.setExperienceLevel(employee.getExperienceLevel().name());
                    dto.setConfidenceScore(pythonResponse.getConfidence());
                    dto.setSkillMatchScore(skillMatchScore);
                    dto.setSkillSimilarity(pythonResponse.getSkillSimilarity());
                    dto.setCurrentWorkload(employee.getCurrentWorkload());
                    dto.setOnTimeRate(employee.getOnTimeRate());
                    dto.setMatchingSkills(matchingSkills);
                    results.add(dto);
                }

            } catch (Exception e) {
                System.err.println("Python call failed for employee " + employee.getId() + ": " + e.getMessage());
            }
        }

        // 5. Trier par confidence et retourner top 5
        return results.stream()
                .sorted(Comparator.comparingDouble(EmployeeRecommendationDTO::getConfidenceScore).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }
}