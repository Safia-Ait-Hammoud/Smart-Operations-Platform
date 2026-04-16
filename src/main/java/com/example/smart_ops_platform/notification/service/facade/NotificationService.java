package com.example.smart_ops_platform.notification.service.facade;

import com.example.smart_ops_platform.notification.controller.dto.NotificationDto;
import java.util.List;

public interface NotificationService {
    List<NotificationDto> findAll();

    NotificationDto create(NotificationDto dto);
    // Add more service methods as needed
}
