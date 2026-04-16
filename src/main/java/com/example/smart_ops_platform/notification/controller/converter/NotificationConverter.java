package com.example.smart_ops_platform.notification.controller.converter;

import com.example.smart_ops_platform.notification.bean.Notification;
import com.example.smart_ops_platform.notification.controller.dto.NotificationDto;

public class NotificationConverter {
    public static NotificationDto toDto(Notification entity) {
        NotificationDto dto = new NotificationDto();
        dto.setId(entity.getId());
        dto.setType(entity.getType());
        dto.setTitle(entity.getTitle());
        dto.setMessage(entity.getMessage());
        dto.setIsRead(entity.getIsRead());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setRecipientId(
                entity.getRecipient() != null
                        ? entity.getRecipient().getId()   // ✅ Long
                        : null
        );
        return dto;
    }
    // Add fromDto if needed
}
