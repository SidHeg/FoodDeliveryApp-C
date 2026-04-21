package edu.classproject.notification;

/**
 * Interface for sending notifications when order status changes
 */
public interface NotificationService {
    /**
     * Send notification when order is placed
     */
    void notifyOrderPlaced(String userId, String orderId);

    /**
     * Send notification when order is confirmed
     */
    void notifyOrderConfirmed(String userId, String orderId);

    /**
     * Send notification when payment fails
     */
    void notifyPaymentFailed(String userId, String orderId, String reason);

    /**
     * Send notification when order is being prepared
     */
    void notifyOrderPreparing(String userId, String orderId);

    /**
     * Send notification when order is out for delivery
     */
    void notifyOutForDelivery(String userId, String orderId);

    /**
     * Send notification when order is ready for pickup
     */
    void notifyOrderReady(String userId, String orderId);

    /**
     * Send notification when order is delivered
     */
    void notifyDelivered(String userId, String orderId);
}
