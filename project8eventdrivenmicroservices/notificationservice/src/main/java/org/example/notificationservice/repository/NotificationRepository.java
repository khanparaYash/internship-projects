package org.example.notificationservice.repository;


import org.example.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for notification persistence operations.
 */
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    /**
     * Checks whether a notification already exists for an event.
     *
     * @param eventId event identifier
     * @return {@code true} if a notification exists; otherwise {@code false}
     */
    boolean existsByEventId(String eventId);
}