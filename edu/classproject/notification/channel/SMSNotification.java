package edu.classproject.notification.channel;

/**
 * SMS notification implementation (mock)
 */
public class SMSNotification implements NotificationChannel {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[SMS] To: " + recipient);
        System.out.println("[SMS] Message: " + message);
        System.out.println("[SMS] SMS sent successfully");
    }
}
