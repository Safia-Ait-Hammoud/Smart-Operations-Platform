package com.example.smart_ops_platform.notification.service.impl;

import com.example.smart_ops_platform.User_Management.bean.User;
import com.example.smart_ops_platform.User_Management.repository.UserRepository;
import com.example.smart_ops_platform.notification.bean.Notification;
import com.example.smart_ops_platform.notification.controller.converter.NotificationConverter;
import com.example.smart_ops_platform.notification.controller.dto.NotificationDto;
import com.example.smart_ops_platform.notification.repository.NotificationRepository;
import com.example.smart_ops_platform.notification.service.facade.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public List<NotificationDto> findAll() {
        return notificationRepository.findAll().stream()
                .map(NotificationConverter::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationDto findById(Long id) {
        return notificationRepository.findById(id)
                .map(NotificationConverter::toDto)
                .orElse(null);
    }

    @Override
    public NotificationDto create(NotificationDto dto) {
        Notification entity = new Notification();
        entity.setType(dto.getType());
        entity.setTitle(dto.getTitle());
        entity.setMessage(dto.getMessage());
        entity.setIsRead(false);
        User user = userRepository.findById(dto.getRecipientId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        entity.setRecipient(user);

        Notification saved = notificationRepository.save(entity);
        return NotificationConverter.toDto(saved);
    }

    @Override
    public NotificationDto update(NotificationDto dto) {
        if (notificationRepository.findById(dto.getId()).isEmpty())
            return null;
        Notification entity = notificationRepository.findById(dto.getId()).get();
        if (dto.getType() != null)
            entity.setType(dto.getType());
        if (dto.getTitle() != null)
            entity.setTitle(dto.getTitle());
        if (dto.getMessage() != null)
            entity.setMessage(dto.getMessage());
        if (dto.getIsRead() != null)
            entity.setIsRead(dto.getIsRead());
        Notification updated = notificationRepository.save(entity);
        return NotificationConverter.toDto(updated);
    }

    @Override
    @Transactional
    public int deleteById(Long id) {
        if (notificationRepository.findById(id).isEmpty())
            return -1;
        notificationRepository.deleteById(id);
        return 1;
    }
}
