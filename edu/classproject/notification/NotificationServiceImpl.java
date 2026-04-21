package edu.classproject.notification;

import edu.classproject.notification.channel.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of NotificationService
 * Sends notifications through multiple channels when order status changes
 * Handles delivery failures without crashing the core flow
 */
public class NotificationServiceImpl implements NotificationService {
    private List<NotificationChannel> channels;

    public NotificationServiceImpl() {
        this.channels = new ArrayList<>();
        // Initialize all notification channels
        this.channels.add(new ConsoleNotification());
        this.channels.add(new EmailNotification());
        this.channels.add(new SMSNotification());
    }

    @Override
    public void notifyOrderPlaced(String userId, String orderId) {
        validateInput(userId, orderId);
        String message = String.format("Your order #%s has been placed successfully!", orderId);
        sendNotification(userId, message);
    }

    @Override
    public void notifyOrderConfirmed(String userId, String orderId) {
        validateInput(userId, orderId);
        String message = String.format("Your order #%s has been confirmed!", orderId);
        sendNotification(userId, message);
    }

    @Override
    public void notifyPaymentFailed(String userId, String orderId, String reason) {
        validateInput(userId, orderId);
        if (reason == null || reason.isEmpty()) {
            reason = "Unknown reason";
        }
        String message = String.format("Payment failed for order #%s. Reason: %s", orderId, reason);
        sendNotificationWithErrorHandling(userId, message);
    }

    @Override
    public void notifyOrderPreparing(String userId, String orderId) {
        validateInput(userId, orderId);
        String message = String.format("Your order #%s is being prepared.", orderId);
        sendNotification(userId, message);
    }

    @Override
    public void notifyOutForDelivery(String userId, String orderId) {
        validateInput(userId, orderId);
        String message = String.format("Your order #%s is out for delivery!", orderId);
        sendNotificationWithErrorHandling(userId, message);
    }

    @Override
    public void notifyOrderReady(String userId, String orderId) {
        validateInput(userId, orderId);
        String message = String.format("Your order #%s is ready for pickup!", orderId);
        sendNotification(userId, message);
    }

    @Override
    public void notifyDelivered(String userId, String orderId) {
        validateInput(userId, orderId);
        String message = String.format("Your order #%s has been delivered. Thank you!", orderId);
        sendNotificationWithErrorHandling(userId, message);
    }

    /**
     * Validate user ID and order ID
     */
    private void validateInput(String userId, String orderId) {
        if (userId == null || userId.isEmpty()) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        if (orderId == null || orderId.isEmpty()) {
            throw new IllegalArgumentException("Invalid order ID");
        }
    }

    /**
     * Send notification through all available channels
     * Throws exception on failure (strict mode)
     */
    private void sendNotification(String userId, String message) {
        try {
            for (NotificationChannel channel : channels) {
                channel.send(userId, message);
            }
        } catch (Exception e) {
            System.out.println("ERROR: Failed to send notification - " + e.getMessage());
            throw new RuntimeException("Notification failure", e);
        }
    }

    /**
     * Send notification through all available channels
     * Handles delivery failures gracefully without crashing
     * (Logs errors but doesn't throw exceptions)
     */
    private void sendNotificationWithErrorHandling(String userId, String message) {
        boolean anyChannelFailed = false;
        Exception lastException = null;

        for (NotificationChannel channel : channels) {
            try {
                channel.send(userId, message);
            } catch (Exception e) {
                anyChannelFailed = true;
                lastException = e;
                System.out.println("WARNING: Notification sent to user " + userId +
                    " failed on channel: " + channel.getClass().getSimpleName() +
                    " - Error: " + e.getMessage());
            }
        }

        // Log overall status but don't crash the flow
        if (anyChannelFailed) {
            System.out.println("NOTIFICATION DELIVERY PARTIALLY FAILED - Core order flow continues");
            System.out.println("Last error: " + lastException.getMessage());
        }
    }
}

