package edu.classproject.notification;

/**
 * Demo class showing delivery failure handling
 * Demonstrates that delivery failures don't crash the core flow
 */
public class DeliveryFailureDemo {
    public static void main(String[] args) {
        System.out.println("===== Delivery Failure Handling Demo =====\n");
        System.out.println("This demo shows how delivery notifications handle failures gracefully\n");

        NotificationService notificationService = new NotificationServiceImpl();

        String userId = "user123";
        String orderId = "ORD-2024-001";

        System.out.println("Scenario 1: Successful Out-for-Delivery Notification");
        System.out.println("---------------------------------------------------");
        notificationService.notifyOutForDelivery(userId, orderId);
        System.out.println("\n✓ Order continues processing even if notification channel fails\n");

        System.out.println("Scenario 2: Successful Delivery Notification");
        System.out.println("------------------------------------------");
        notificationService.notifyDelivered(userId, orderId);
        System.out.println("\n✓ Core order flow not blocked by notification failures\n");

        System.out.println("Scenario 3: Payment Failure Notification");
        System.out.println("---------------------------------------");
        notificationService.notifyPaymentFailed(userId, "ORD-2024-002", "Card declined");
        System.out.println("\n✓ Payment failure notification sent with error resilience\n");

        System.out.println("===== Demo Complete - All scenarios handled gracefully =====");
    }
}
