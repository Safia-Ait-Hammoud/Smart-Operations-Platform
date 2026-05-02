package com.example.smart_ops_platform.notification.repository;

import com.example.smart_ops_platform.notification.bean.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // Add custom queries if needed
}
