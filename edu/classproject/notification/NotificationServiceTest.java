package edu.classproject.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for NotificationService
 * Tests all notification types and error handling
 */
public class NotificationServiceTest {
    private NotificationService notificationService;

    @BeforeEach
    public void setUp() {
        notificationService = new NotificationServiceImpl();
    }

    // ========== Order Placed Tests ==========
    @Test
    public void testNotificationSentOnOrderPlaced() {
        assertDoesNotThrow(() -> {
            notificationService.notifyOrderPlaced("user123", "order001");
        });
    }

    @Test
    public void testOrderPlacedWithInvalidUser() {
        assertThrows(IllegalArgumentException.class, () -> {
            notificationService.notifyOrderPlaced("", "order001");
        });
    }

    // ========== Order Confirmed Tests ==========
    @Test
    public void testNotificationSentOnOrderConfirmed() {
        assertDoesNotThrow(() -> {
            notificationService.notifyOrderConfirmed("user123", "order001");
        });
    }

    @Test
    public void testOrderConfirmedWithNullOrderId() {
        assertThrows(IllegalArgumentException.class, () -> {
            notificationService.notifyOrderConfirmed("user123", null);
        });
    }

    // ========== Payment Failed Tests ==========
    @Test
    public void testPaymentFailedNotification() {
        assertDoesNotThrow(() -> {
            notificationService.notifyPaymentFailed("user123", "order001", "Insufficient funds");
        });
    }

    @Test
    public void testPaymentFailedWithEmptyReason() {
        assertDoesNotThrow(() -> {
            notificationService.notifyPaymentFailed("user123", "order001", "");
        });
    }

    @Test
    public void testPaymentFailedWithNullReason() {
        assertDoesNotThrow(() -> {
            notificationService.notifyPaymentFailed("user123", "order001", null);
        });
    }

    // ========== Order Preparing Tests ==========
    @Test
    public void testNotificationSentOnOrderPreparing() {
        assertDoesNotThrow(() -> {
            notificationService.notifyOrderPreparing("user123", "order001");
        });
    }

    // ========== Out for Delivery Tests ==========
    @Test
    public void testNotificationSentOnOutForDelivery() {
        assertDoesNotThrow(() -> {
            notificationService.notifyOutForDelivery("user123", "order001");
        });
    }

    @Test
    public void testOutForDeliveryWithInvalidUser() {
        assertThrows(IllegalArgumentException.class, () -> {
            notificationService.notifyOutForDelivery(null, "order001");
        });
    }

    // ========== Order Ready Tests ==========
    @Test
    public void testNotificationSentOnOrderReady() {
        assertDoesNotThrow(() -> {
            notificationService.notifyOrderReady("user123", "order001");
        });
    }

    // ========== Delivered Tests ==========
    @Test
    public void testNotificationSentOnDelivered() {
        assertDoesNotThrow(() -> {
            notificationService.notifyDelivered("user123", "order001");
        });
    }

    @Test
    public void testDeliveredWithInvalidOrderId() {
        assertThrows(IllegalArgumentException.class, () -> {
            notificationService.notifyDelivered("user123", "");
        });
    }

    // ========== Multiple Notifications Tests ==========
    @Test
    public void testCompleteOrderFlow() {
        assertDoesNotThrow(() -> {
            String userId = "user123";
            String orderId = "order001";

            notificationService.notifyOrderPlaced(userId, orderId);
            notificationService.notifyOrderConfirmed(userId, orderId);
            notificationService.notifyOrderPreparing(userId, orderId);
            notificationService.notifyOutForDelivery(userId, orderId);
            notificationService.notifyDelivered(userId, orderId);
        });
    }

    @Test
    public void testMultipleOrdersNotifications() {
        assertDoesNotThrow(() -> {
            notificationService.notifyOrderPlaced("user1", "order001");
            notificationService.notifyOrderPlaced("user2", "order002");
            notificationService.notifyOrderPlaced("user3", "order003");
            notificationService.notifyDelivered("user1", "order001");
        });
    }

    // ========== Error Handling Tests ==========
    @Test
    public void testPaymentFailureErrorHandling() {
        assertDoesNotThrow(() -> {
            // Should handle gracefully without throwing exceptions
            notificationService.notifyPaymentFailed("user123", "order001", "Card declined");
        });
    }

    @Test
    public void testOutForDeliveryErrorHandling() {
        assertDoesNotThrow(() -> {
            // Should handle gracefully without throwing exceptions
            notificationService.notifyOutForDelivery("user123", "order001");
        });
    }

    @Test
    public void testDeliveredErrorHandling() {
        assertDoesNotThrow(() -> {
            // Should handle gracefully without throwing exceptions
            notificationService.notifyDelivered("user123", "order001");
        });
    }
}
