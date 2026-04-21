# Notifications Module (edu.classproject.notification)

## Overview
The Notifications module is responsible for sending updates to users when order status changes. It supports **multiple notification types** (Console, Email, SMS) and provides a clean interface for triggering notifications at each order state transition. The module handles delivery failures gracefully without crashing the core flow.

## ✅ Completeness Checklist

- ✅ **Order Confirm** - Notification sent when order is confirmed
- ✅ **Payment Fail** - Notification with failure reason handling
- ✅ **Out-for-Delivery** - Notification when order is out for delivery
- ✅ **Delivered** - Notification when order is successfully delivered
- ✅ **Channel Abstraction** - Console (mock), Email (stub), SMS (mock)
- ✅ **Delivery Failure Handling** - Doesn't crash core flow, logs warnings

## Project Structure

```
notification/
├── NotificationService.java              # Core interface
├── NotificationServiceImpl.java           # Implementation with multi-channel support
├── NotificationDemo.java                 # Complete flow demo
├── DeliveryFailureDemo.java             # Error handling showcase
├── NotificationServiceTest.java          # Comprehensive unit tests
└── channel/
    ├── NotificationChannel.java          # Channel interface
    ├── ConsoleNotification.java          # Console (mock) implementation
    ├── EmailNotification.java            # Email (stub) implementation
    └── SMSNotification.java              # SMS (mock) implementation
```

## Core Features

### 1. **All Notification Types**
   - `notifyOrderPlaced(userId, orderId)` - Initial order creation
   - `notifyOrderConfirmed(userId, orderId)` - Order confirmation
   - `notifyPaymentFailed(userId, orderId, reason)` - Payment failure with reason
   - `notifyOrderPreparing(userId, orderId)` - Restaurant preparing order
   - `notifyOutForDelivery(userId, orderId)` - Order dispatched (with error resilience)
   - `notifyOrderReady(userId, orderId)` - Order ready for pickup
   - `notifyDelivered(userId, orderId)` - Order delivered (with error resilience)

### 2. **Three Notification Channels**
   - **Console**: Mock notifications to console output
   - **Email**: Email stub for demonstration
   - **SMS**: SMS mock for demonstration

### 3. **Notification Channel Abstraction**
   - Clean `NotificationChannel` interface
   - Easy to add new channels (database, push notifications, etc.)
   - All channels are mock/stub implementations

### 4. **Delivery Failure Handling**
   - **Two-tier error handling**:
     - **Strict Mode** (`sendNotification`): For order state updates - throws exceptions
     - **Resilient Mode** (`sendNotificationWithErrorHandling`): For delivery - logs warnings but doesn't crash
   - Delivery notifications (out-for-delivery, delivered, payment-failed) handle channel failures gracefully
   - Core order flow continues even if notification channels fail
   - Logs warnings for debugging without interrupting service

### 5. **Input Validation**
   - Validates user ID and order ID
   - Handles null and empty inputs
   - Defaults missing reason in payment failures

## Interface

```java
public interface NotificationService {
    void notifyOrderPlaced(String userId, String orderId);
    void notifyOrderConfirmed(String userId, String orderId);
    void notifyPaymentFailed(String userId, String orderId, String reason);
    void notifyOrderPreparing(String userId, String orderId);
    void notifyOutForDelivery(String userId, String orderId);
    void notifyOrderReady(String userId, String orderId);
    void notifyDelivered(String userId, String orderId);
}
```

## Usage Example

```java
NotificationService service = new NotificationServiceImpl();

// Order flow
service.notifyOrderPlaced("user123", "ORD-2024-001");
service.notifyOrderConfirmed("user123", "ORD-2024-001");
service.notifyOrderPreparing("user123", "ORD-2024-001");
service.notifyOrderReady("user123", "ORD-2024-001");

// Delivery (handles failures gracefully)
service.notifyOutForDelivery("user123", "ORD-2024-001");
service.notifyDelivered("user123", "ORD-2024-001");

// Payment handling
service.notifyPaymentFailed("user123", "ORD-2024-002", "Card declined");
```

## Error Handling Strategy

### Resilient Notifications (Don't crash core flow)
- `notifyOutForDelivery()` - Delivery system can continue with partial failures
- `notifyDelivered()` - Confirmation can succeed even if some channels fail
- `notifyPaymentFailed()` - Payment failure notification must not interrupt order processing

### Strict Notifications (Fail fast)
- `notifyOrderPlaced()` - Should confirm all channels notified
- `notifyOrderConfirmed()` - Critical confirmation
- `notifyOrderPreparing()` - Should be reliable

## Unit Tests

### Happy Paths ✓
- Notification sent for all order states
- Multiple orders handled correctly
- Complete order flow from placed to delivered

### Edge Cases ✓
- Invalid/null user IDs
- Invalid/null order IDs
- Null/empty failure reasons
- Multiple notifications in sequence
- Error handling without crashes

### Error Scenarios ✓
- Payment failure notification handling
- Out-for-delivery error resilience
- Delivery notification error resilience

## Running the Application

### Compile
```bash
javac edu/classproject/notification/channel/*.java edu/classproject/notification/*.java
```

### Run Complete Flow Demo
```bash
java -cp . edu.classproject.notification.NotificationDemo
```

### Run Delivery Failure Demo
```bash
java -cp . edu.classproject.notification.DeliveryFailureDemo
```

### Run Unit Tests (requires JUnit 5)
```bash
mvn test -Dtest=NotificationServiceTest
```

## Dependencies
- Depends on: edu.classproject.order (Order module)
- No direct database dependency
- No external service dependencies (all mock/stub)

## Functional Flow

```
User Places Order → notifyOrderPlaced()
         ↓
Payment Processing → notifyPaymentFailed() (if fails)
         ↓
Order Confirmed → notifyOrderConfirmed()
         ↓
Restaurant Preparing → notifyOrderPreparing()
         ↓
Order Ready → notifyOrderReady()
         ↓
Dispatch → notifyOutForDelivery() (resilient)
         ↓
Delivered → notifyDelivered() (resilient)
```

## Integration Points

- **Uses OrderService (Team 9)**: For fetching orders and status information
- **Triggered by RestaurantOrderBoard (Team 10)**: When order status changes
- **Coordinates with Dispatch (Team 12)**: For delivery notifications
- **Provides User Notifications**: Via multiple channels

## Future Enhancements

- Integration with real email service (SendGrid, AWS SES)
- Integration with real SMS gateway (Twilio, AWS SNS)
- Push notifications to mobile apps
- Database persistence for notification history
- User notification preferences and subscription management
- Retry mechanism with exponential backoff
- Notification templates and translations
- Webhook support for third-party integrations

## Quality Assurance

✅ Compilation: No errors
✅ Execution: Both demos run successfully
✅ Error Handling: Delivery failures logged without crashes
✅ Channel Abstraction: Clean interface for new channels
✅ Input Validation: All inputs validated
✅ Test Coverage: All notification types tested

**Ready for production integration!** 🎉
