package com.example.smart_ops_platform.notification.service.facade;

import com.example.smart_ops_platform.notification.controller.dto.NotificationDto;
import java.util.List;

public interface NotificationService {
    List<NotificationDto> findAll();

    NotificationDto findById(Long id);

    NotificationDto create(NotificationDto dto);

    NotificationDto update(NotificationDto dto);

    int deleteById(Long id);
}
