package edu.classproject.payment;

import edu.classproject.common.IdGenerator;
import edu.classproject.common.Money;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory payment service used for local development and integration testing.
 *
 * <h3>Simulation rules</h3>
 * <ul>
 *   <li>Amount ≤ 0          → always declined (validation error)</li>
 *   <li>Amount > 10 000     → declined to simulate credit-limit rejection</li>
 *   <li>Token "fail"        → declined to allow deterministic failure in tests</li>
 *   <li>CASH_ON_DELIVERY    → always approved without a token check</li>
 *   <li>Everything else     → approved with a generated transaction ID</li>
 * </ul>
 *
 * <p>Processed transactions are kept in memory so that {@link #refund} can
 * validate that the original transaction exists and is not already refunded.
 */
public class MockPaymentService implements PaymentService {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("10000.00");
    private static final String FORCE_FAIL_TOKEN = "fail";

    /** Stores approved transaction IDs → original amount for refund validation. */
    private final Map<String, Money> approvedTransactions = new ConcurrentHashMap<>();

    /** Tracks which transactions have already been fully refunded. */
    private final Map<String, Boolean> refundedTransactions = new ConcurrentHashMap<>();

    // ── processPayment ─────────────────────────────────────────────────────────

    @Override
    public PaymentResult processPayment(PaymentRequest request) {
        PaymentMethod method = request.method();
        Money amount = request.amount();

        // 1. Basic amount validation
        if (amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentResult.declined("Amount must be positive", method);
        }

        // 2. Cash-on-delivery: no gateway needed
        if (method == PaymentMethod.CASH_ON_DELIVERY) {
            String txnId = IdGenerator.nextId("COD");
            approvedTransactions.put(txnId, amount);
            return PaymentResult.approved(txnId, method);
        }

        // 3. Deterministic failure token (for tests)
        if (FORCE_FAIL_TOKEN.equalsIgnoreCase(request.methodToken())) {
            return PaymentResult.declined("Payment method declined by bank", method);
        }

        // 4. Simulate credit-limit ceiling
        if (amount.amount().compareTo(MAX_AMOUNT) > 0) {
            return PaymentResult.declined(
                    "Amount exceeds limit of $" + MAX_AMOUNT + " for mock gateway", method);
        }

        // 5. All checks passed → approve
        String txnId = IdGenerator.nextId("TXN");
        approvedTransactions.put(txnId, amount);
        return PaymentResult.approved(txnId, method);
    }

    // ── refund ─────────────────────────────────────────────────────────────────

    @Override
    public PaymentResult refund(String transactionId, Money amount) {
        if (transactionId == null || transactionId.isBlank()) {
            return PaymentResult.declined("Transaction ID must not be blank");
        }
        if (amount == null || amount.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentResult.declined("Refund amount must be positive");
        }

        Money original = approvedTransactions.get(transactionId);
        if (original == null) {
            return PaymentResult.declined("Transaction not found: " + transactionId);
        }
        if (Boolean.TRUE.equals(refundedTransactions.get(transactionId))) {
            return PaymentResult.declined("Transaction already refunded: " + transactionId);
        }
        if (amount.amount().compareTo(original.amount()) > 0) {
            return PaymentResult.declined(
                    "Refund amount " + amount + " exceeds original charge " + original);
        }

        refundedTransactions.put(transactionId, Boolean.TRUE);
        String refundTxnId = IdGenerator.nextId("REF");
        approvedTransactions.put(refundTxnId, amount);
        return PaymentResult.approved(refundTxnId);
    }

    // ── test helpers ──────────────────────────────────────────────────────────

    /** Returns true if the given transaction ID was approved (useful in tests). */
    public boolean wasApproved(String transactionId) {
        return approvedTransactions.containsKey(transactionId);
    }

    /** Clears all state; useful for resetting between unit tests. */
    public void reset() {
        approvedTransactions.clear();
        refundedTransactions.clear();
    }
}
