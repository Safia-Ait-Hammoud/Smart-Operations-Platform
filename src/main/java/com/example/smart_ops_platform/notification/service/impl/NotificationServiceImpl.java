package com.example.smart_ops_platform.notification.service.impl;

import com.example.smart_ops_platform.notification.bean.Notification;
import com.example.smart_ops_platform.notification.controller.converter.NotificationConverter;
import com.example.smart_ops_platform.notification.controller.dto.NotificationDto;
import com.example.smart_ops_platform.notification.repository.NotificationRepository;
import com.example.smart_ops_platform.notification.service.facade.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public List<NotificationDto> findAll() {
        return notificationRepository.findAll().stream()
                .map(NotificationConverter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationDto create(NotificationDto dto) {
        Notification entity = new Notification();
        entity.setType(dto.getType());
        entity.setTitle(dto.getTitle());
        entity.setMessage(dto.getMessage());
        entity.setIsRead(false);
        Notification saved = notificationRepository.save(entity);
        return NotificationConverter.toDto(saved);
    }
}
