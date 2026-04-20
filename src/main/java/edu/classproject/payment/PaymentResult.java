package edu.classproject.payment;

import java.time.Instant;

/**
 * The outcome of a payment attempt.
 *
 * <ul>
 *   <li>{@code success}       – whether the charge was approved</li>
 *   <li>{@code transactionId} – gateway-issued ID; non-null on success, null on failure</li>
 *   <li>{@code message}       – human-readable result description or decline reason</li>
 *   <li>{@code method}        – the payment method used (useful for receipts)</li>
 *   <li>{@code processedAt}   – timestamp of the gateway response</li>
 * </ul>
 */
public record PaymentResult(
        boolean success,
        String transactionId,
        String message,
        PaymentMethod method,
        Instant processedAt
) {

    // ── Factory helpers ────────────────────────────────────────────────────────

    public static PaymentResult approved(String transactionId, PaymentMethod method) {
        return new PaymentResult(true, transactionId, "Payment approved", method, Instant.now());
    }

    public static PaymentResult declined(String reason, PaymentMethod method) {
        return new PaymentResult(false, null, reason, method, Instant.now());
    }

    /** Backward-compatible overload used by MockPaymentService and tests. */
    public static PaymentResult approved(String transactionId) {
        return approved(transactionId, null);
    }

    public static PaymentResult declined(String reason) {
        return declined(reason, null);
    }

    // ── Convenience accessors ──────────────────────────────────────────────────

    /** Returns true when the payment was processed but the card/UPI was declined. */
    public boolean isDeclined() {
        return !success;
    }

    @Override
    public String toString() {
        return success
                ? "PaymentResult[APPROVED txn=" + transactionId + " method=" + method + "]"
                : "PaymentResult[DECLINED reason=" + message + "]";
    }
}
