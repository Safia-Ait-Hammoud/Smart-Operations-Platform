package com.example.smart_ops_platform.AI_Module.service.impl;

import com.example.smart_ops_platform.AI_Module.bean.ProductivityScore;
import com.example.smart_ops_platform.AI_Module.controller.converter.ProductivityScoreConverter;
import com.example.smart_ops_platform.AI_Module.controller.dto.ProductivityScoreDTO;
import com.example.smart_ops_platform.AI_Module.repository.ProductivityScoreRepository;
import com.example.smart_ops_platform.AI_Module.service.facade.ProductivityScoreService;
import com.example.smart_ops_platform.LeaveManagement.bean.LeaveRequest;
import com.example.smart_ops_platform.LeaveManagement.repository.LeaveRequestRepository;
import com.example.smart_ops_platform.Project_Management.bean.Task;
import com.example.smart_ops_platform.Project_Management.repository.TaskRepository;
import com.example.smart_ops_platform.User_Management.bean.Employee;
import com.example.smart_ops_platform.User_Management.repository.EmployeeRepository;
import com.example.smart_ops_platform.bean_enums.LeaveType;
import com.example.smart_ops_platform.bean_enums.TaskStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductivityScoreServiceImpl implements ProductivityScoreService {

    private final ProductivityScoreRepository repository;
    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final ObjectMapper objectMapper;

    @Value("${ai.model.url:http://localhost:8000/api/v1/Productivity/predict}")
    private String aiModelUrl;

    private final ProductivityScoreConverter converter;

    public ProductivityScoreServiceImpl(ProductivityScoreRepository repository,
                                        ProductivityScoreConverter converter,
                                        EmployeeRepository employeeRepository,
                                        TaskRepository taskRepository,
                                        LeaveRequestRepository leaveRequestRepository,
                                        ObjectMapper objectMapper) {
        this.repository = repository;
        this.converter = converter;
        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.objectMapper = objectMapper;
    }

    // ─────────────────────────────────────────────────────────────
    // CRUD (UNCHANGED)
    // ─────────────────────────────────────────────────────────────

    @Override
    public ProductivityScore save(ProductivityScore score) {
        return repository.save(score);
    }

    @Override
    public List<ProductivityScore> findByEmployee(Employee employee) {
        return repository.findByEmployee(employee);
    }

    @Override
    public List<ProductivityScore> findByEmployeeAndPeriod(Employee employee, LocalDate start, LocalDate end) {
        return repository.findByEmployeeAndPeriodStartGreaterThanEqualAndPeriodEndLessThanEqual(
                employee, start, end);
    }

    @Override
    public List<ProductivityScoreDTO> findAll() {
        return repository.findAll().stream()
                .map(converter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ProductivityScoreDTO findById(Long id) {
        return repository.findById(id)
                .map(converter::toDto)
                .orElse(null);
    }

    @Override
    public ProductivityScoreDTO update(ProductivityScoreDTO dto) {
        if (repository.findById(dto.getId()).isEmpty())
            return null;

        ProductivityScore entity = repository.findById(dto.getId()).get();

        if (dto.getScore() != null)
            entity.setScore(dto.getScore());
        if (dto.getPeriodStart() != null)
            entity.setPeriodStart(dto.getPeriodStart());
        if (dto.getPeriodEnd() != null)
            entity.setPeriodEnd(dto.getPeriodEnd());

        return converter.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (repository.findById(id).isEmpty())
            return -1;
        repository.deleteById(id);
        return 1;
    }

    // ─────────────────────────────────────────────────────────────
    // NEW: AI + COMPUTE ENGINE (INTEGRATED)
    // ─────────────────────────────────────────────────────────────

    @Transactional
    public ProductivityScoreDTO computeAndSave(Long employeeId,
                                               LocalDate periodStart,
                                               LocalDate periodEnd) throws Exception {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));

        List<Task> periodTasks = taskRepository
                .findByAssignedToIdAndDueDateBetween(employeeId, periodStart, periodEnd);

        List<LeaveRequest> periodLeaves = leaveRequestRepository
                .findByEmployee_IdAndStartDateBetween(employeeId, periodStart, periodEnd)
                .stream()
                .filter(l -> l.getStatus().name().equals("APPROVED"))
                .collect(Collectors.toList());

        Metrics m = computeMetrics(periodTasks, periodLeaves, periodStart, periodEnd, employeeId);

        Map<String, Object> payload = buildPayload(employee, m, periodStart, periodEnd);

        double aiScore = callAiModel(payload);

        ProductivityScore entity = new ProductivityScore();
        entity.setEmployee(employee);
        entity.setScore(aiScore);
        entity.setTasksCompleted(m.tasksCompleted);
        entity.setTasksAssigned(m.tasksAssigned);
        entity.setOnTimeDeliveryRate(m.onTimeDeliveryRate * 100);
        entity.setLeaveFrequency(m.leaveFrequency);
        entity.setSickLeaveDays(m.sickLeaveDays);
        entity.setHoursRatio(m.hoursRatio);
        entity.setPeriodStart(periodStart);
        entity.setPeriodEnd(periodEnd);

        return converter.toDto(repository.save(entity));
    }

    // ─────────────────────────────────────────────────────────────
    // METRICS ENGINE (UNCHANGED LOGIC)
    // ─────────────────────────────────────────────────────────────

    private static class Metrics {
        int tasksAssigned;
        int tasksCompleted;
        int tasksOverdue;
        double completionRate;
        double onTimeDeliveryRate;
        int leaveDays;
        int sickLeaveDays;
        int leaveFrequency;
        double hoursRatio;
        int daysWorked;
        double workloadPercent;
        double productivityTrend;
        String scenario;
    }

    private Metrics computeMetrics(List<Task> tasks,
                                   List<LeaveRequest> leaves,
                                   LocalDate periodStart,
                                   LocalDate periodEnd,
                                   Long employeeId) {

        Metrics m = new Metrics();
        LocalDate today = LocalDate.now();

        m.tasksAssigned = tasks.size();

        m.tasksCompleted = (int) tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count();

        m.tasksOverdue = (int) tasks.stream()
                .filter(t -> t.getDueDate() != null
                        && t.getDueDate().isBefore(today)
                        && t.getStatus() != TaskStatus.DONE)
                .count();

        m.completionRate = m.tasksAssigned == 0 ? 0.0
                : (double) m.tasksCompleted / m.tasksAssigned;

        List<Task> completedWithDates = tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE
                        && t.getCompletedAt() != null
                        && t.getDueDate() != null)
                .toList();

        if (completedWithDates.isEmpty()) {
            m.onTimeDeliveryRate = 0.0;
        } else {
            long onTime = completedWithDates.stream()
                    .filter(t -> !t.getCompletedAt().toLocalDate().isAfter(t.getDueDate()))
                    .count();
            m.onTimeDeliveryRate = (double) onTime / completedWithDates.size();
        }

        int totalEstimated = tasks.stream()
                .filter(t -> t.getEstimatedHours() != null)
                .mapToInt(Task::getEstimatedHours).sum();

        int totalActual = tasks.stream()
                .filter(t -> t.getActualHours() != null)
                .mapToInt(Task::getActualHours).sum();

        m.hoursRatio = totalEstimated == 0 ? 1.0 : (double) totalActual / totalEstimated;

        m.leaveFrequency = leaves.size();

        m.leaveDays = leaves.stream()
                .filter(l -> l.getType() != LeaveType.SICK)
                .mapToInt(LeaveRequest::getDurationInDays).sum();

        m.sickLeaveDays = leaves.stream()
                .filter(l -> l.getType() == LeaveType.SICK)
                .mapToInt(LeaveRequest::getDurationInDays).sum();

        int periodLength = (int) ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        m.daysWorked = Math.max(0, periodLength - (m.leaveDays + m.sickLeaveDays));

        m.productivityTrend = repository
                .findTopByEmployeeIdOrderByPeriodEndDesc(employeeId)
                .map(ProductivityScore::getScore)
                .orElse(0.0);

        m.scenario = deriveScenario(m);

        return m;
    }

    private String deriveScenario(Metrics m) {

        if (m.completionRate >= 0.85 && m.onTimeDeliveryRate >= 0.85)
            return "employe_ideal";

        if (m.sickLeaveDays >= 3)
            return "trop_absent";

        if (m.tasksOverdue > m.tasksCompleted)
            return "senior_en_difficulté";

        if (m.hoursRatio > 1.3)
            return "surchargé";

        if (m.completionRate < 0.5 && m.leaveFrequency > 1)
            return "cas_limite";

        if (m.completionRate > 0.6 && m.completionRate < 0.85)
            return "junior_qui_progresse";

        return "employe_moyen";
    }

    // ─────────────────────────────────────────────────────────────
    // AI CALL (UNCHANGED)
    // ─────────────────────────────────────────────────────────────

    private Map<String, Object> buildPayload(Employee employee,
                                             Metrics m,
                                             LocalDate periodStart,
                                             LocalDate periodEnd) {

        Map<String, Object> payload = new HashMap<>();
        payload.put("employee_id", employee.getId());
        payload.put("experience_level",
                employee.getExperienceLevel() != null
                        ? employee.getExperienceLevel().name() : "JUNIOR");

        payload.put("tasks_assigned", m.tasksAssigned);
        payload.put("tasks_completed", m.tasksCompleted);
        payload.put("tasks_overdue", m.tasksOverdue);
        payload.put("on_time_delivery_rate", m.onTimeDeliveryRate);
        payload.put("completion_rate", m.completionRate);
        payload.put("hours_ratio", m.hoursRatio);
        payload.put("leave_days", m.leaveDays);
        payload.put("sick_leave_days", m.sickLeaveDays);
        payload.put("days_worked", m.daysWorked);
        payload.put("workload_percent", m.workloadPercent);
        payload.put("productivity_trend", m.productivityTrend);
        payload.put("scenario", m.scenario);
        payload.put("period_start", periodStart.atStartOfDay().toString());
        payload.put("period_end", periodEnd.atStartOfDay().toString());

        return payload;
    }

    private double callAiModel(Map<String, Object> payload) throws Exception {
        String body = objectMapper.writeValueAsString(payload);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(aiModelUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("AI model error: " + response.body());
        }

        JsonNode json = objectMapper.readTree(response.body());
        return json.get("productivity_score").asDouble();
    }
    @Override
    public List<ProductivityScoreDTO> getAllByEmployee(Long employeeId) {
        return repository.findByEmployeeId(employeeId)
                .stream()
                .map(converter::toDto)
                .collect(Collectors.toList());
    }
    @Override
    public ProductivityScoreDTO getLatestByEmployee(Long employeeId) {
        return repository.findTopByEmployeeIdOrderByPeriodEndDesc(employeeId)
                .map(converter::toDto)
                .orElseThrow(() ->
                        new RuntimeException("No productivity score found for employee: " + employeeId));
    }

    @Override
    public List<ProductivityScoreDTO> getAll() {
        return repository.findAll()
                .stream().map(converter::toDto).collect(Collectors.toList());
    }

}