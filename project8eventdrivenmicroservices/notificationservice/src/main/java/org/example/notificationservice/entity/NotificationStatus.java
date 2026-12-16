package org.example.notificationservice.entity;

/**
 * Delivery status of a notification.
 */
public enum NotificationStatus {
    /** Notification was delivered successfully. */
    SENT,
    /** Notification delivery failed. */
    FAILED
}