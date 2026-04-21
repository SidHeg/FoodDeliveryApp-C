package edu.classproject.notification.channel;

/**
 * Email notification implementation
 */
public class EmailNotification implements NotificationChannel {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[EMAIL] To: " + recipient);
        System.out.println("[EMAIL] Message: " + message);
        System.out.println("[EMAIL] Email sent successfully");
    }
}
