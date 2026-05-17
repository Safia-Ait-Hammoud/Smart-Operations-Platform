package com.example.smart_ops_platform.AI_Module.controller.facade;

import com.example.smart_ops_platform.AI_Module.controller.dto.EmployeeRecommendationDTO;
import com.example.smart_ops_platform.AI_Module.controller.dto.RecommendationRequestDTO;
import com.example.smart_ops_platform.AI_Module.service.facade.TaskRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskRecommendationController {
    @Autowired
    private TaskRecommendationService taskRecommendationService;

    @PostMapping("/recommend")
    public ResponseEntity<List<EmployeeRecommendationDTO>> getRecommendations(
            @RequestBody RecommendationRequestDTO request) {

        List<EmployeeRecommendationDTO> recommendations =
                taskRecommendationService.getTopRecommendations(request);

        return ResponseEntity.ok(recommendations);
    }
}
