package edu.classproject.notification.channel;

/**
 * Console notification implementation (mock)
 */
public class ConsoleNotification implements NotificationChannel {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[CONSOLE] User: " + recipient);
        System.out.println("[CONSOLE] Message: " + message);
        System.out.println("[CONSOLE] Console notification logged");
    }
}
