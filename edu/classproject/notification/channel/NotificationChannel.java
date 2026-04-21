package edu.classproject.notification.channel;

/**
 * Interface for different notification channels
 */
public interface NotificationChannel {
    void send(String recipient, String message);
}
