package edu.classproject.notification;

/**
 * Demo class showing how to use the NotificationService
 */
public class NotificationDemo {
    public static void main(String[] args) {
        NotificationService notificationService = new NotificationServiceImpl();

        System.out.println("===== Complete Order Notification Flow Demo =====\n");

        String userId = "user123";
        String orderId = "ORD-2024-001";

        // Step 1: Order Placed
        System.out.println("Step 1: Order Placed");
        System.out.println("-------------------");
        notificationService.notifyOrderPlaced(userId, orderId);
        System.out.println();

        // Step 2: Order Confirmed
        System.out.println("Step 2: Order Confirmed");
        System.out.println("----------------------");
        notificationService.notifyOrderConfirmed(userId, orderId);
        System.out.println();

        // Step 3: Order Preparing
        System.out.println("Step 3: Order Preparing");
        System.out.println("----------------------");
        notificationService.notifyOrderPreparing(userId, orderId);
        System.out.println();

        // Step 4: Order Ready for Pickup
        System.out.println("Step 4: Order Ready for Pickup");
        System.out.println("------------------------------");
        notificationService.notifyOrderReady(userId, orderId);
        System.out.println();

        // Step 5: Out for Delivery
        System.out.println("Step 5: Out for Delivery");
        System.out.println("------------------------");
        notificationService.notifyOutForDelivery(userId, orderId);
        System.out.println();

        // Step 6: Delivered
        System.out.println("Step 6: Delivered");
        System.out.println("-----------------");
        notificationService.notifyDelivered(userId, orderId);
        System.out.println();

        // Step 7: Payment Failed (Edge Case)
        System.out.println("Step 7: Payment Failed (Edge Case)");
        System.out.println("----------------------------------");
        notificationService.notifyPaymentFailed(userId, "ORD-2024-002", "Insufficient funds");
        System.out.println();

        System.out.println("===== Demo Complete =====");
    }
}

