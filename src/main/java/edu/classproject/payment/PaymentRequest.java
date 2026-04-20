package edu.classproject.payment;

import edu.classproject.common.Money;

/**
 * Encapsulates everything needed to process a single payment.
 *
 * @param userId        the customer being charged
 * @param orderId       the order this payment is for (used for audit trail)
 * @param amount        the exact amount to charge
 * @param method        the payment method the customer chose
 * @param methodToken   an opaque token representing the saved payment instrument
 *                      (card token, UPI VPA, wallet ID, etc.).
 *                      {@code null} is accepted for CASH_ON_DELIVERY.
 */
public record PaymentRequest(
        String userId,
        String orderId,
        Money amount,
        PaymentMethod method,
        String methodToken
) {
    public PaymentRequest {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }
        if (amount == null) {
            throw new IllegalArgumentException("amount must not be null");
        }
        if (method == null) {
            throw new IllegalArgumentException("method must not be null");
        }
        if (method != PaymentMethod.CASH_ON_DELIVERY && (methodToken == null || methodToken.isBlank())) {
            throw new IllegalArgumentException("methodToken is required for " + method);
        }
    }

    /** Convenience factory for cash-on-delivery where no token is needed. */
    public static PaymentRequest cashOnDelivery(String userId, String orderId, Money amount) {
        return new PaymentRequest(userId, orderId, amount, PaymentMethod.CASH_ON_DELIVERY, null);
    }
}
