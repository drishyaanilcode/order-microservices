package com.drishya.notificationservice.repository;

import com.drishya.notificationservice.model.ProcessedNotificationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedNotificationEventRepository extends JpaRepository<ProcessedNotificationEvent, String> {
}
