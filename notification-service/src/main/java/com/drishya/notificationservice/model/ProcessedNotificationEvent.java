package com.drishya.notificationservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "processed_notification_events")
public class ProcessedNotificationEvent {

    @Id
    private String eventKey;

    public ProcessedNotificationEvent() {}

    public ProcessedNotificationEvent(String eventKey) {
        this.eventKey = eventKey;
    }

    public String getEventKey() { return eventKey; }
}
