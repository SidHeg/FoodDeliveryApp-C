package edu.classproject.payment;

import edu.classproject.common.Money;

/**
 * Contract for all payment processing in the food delivery application.
 *
 * <p>Implementations can be swapped between a mock (for testing / demo),
 * a Stripe gateway, a Razorpay gateway, etc., without touching calling code.
 */
public interface PaymentService {

    /**
     * Charge a customer for an order.
     *
     * @param request full payment details (user, order, amount, method, token)
     * @return a {@link PaymentResult} indicating success or decline reason
     */
    PaymentResult processPayment(PaymentRequest request);

    /**
     * Backward-compatible overload: charge {@code amount} to {@code userId}
     * using the default payment method on file.
     *
     * <p>Callers should prefer {@link #processPayment(PaymentRequest)} for new code.
     */
    default PaymentResult processPayment(String userId, Money amount) {
        // Build a minimal request; orderId is unknown at this call-site so we use a sentinel.
        PaymentRequest request = new PaymentRequest(
                userId, "LEGACY-" + userId, amount,
                PaymentMethod.CREDIT_CARD, "default-token"
        );
        return processPayment(request);
    }

    /**
     * Refund a previously approved transaction.
     *
     * @param transactionId  the ID returned in the original {@link PaymentResult}
     * @param amount         the amount to refund (may be partial)
     * @return a {@link PaymentResult} for the refund attempt
     */
    PaymentResult refund(String transactionId, Money amount);
}
