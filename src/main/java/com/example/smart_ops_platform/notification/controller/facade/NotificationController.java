package com.example.smart_ops_platform.notification.controller.facade;

import com.example.smart_ops_platform.notification.controller.dto.NotificationDto;
import com.example.smart_ops_platform.notification.service.facade.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public List<NotificationDto> getAll() {
        return notificationService.findAll();
    }

    @PostMapping
    public NotificationDto create(@RequestBody NotificationDto dto) {
        return notificationService.create(dto);
    }

    // Add more endpoints as needed
}
