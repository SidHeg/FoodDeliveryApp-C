package edu.classproject.payment;

import edu.classproject.common.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MockPaymentServiceTest {

    private MockPaymentService service;

    @BeforeEach
    void setUp() {
        service = new MockPaymentService();
    }

    // ── processPayment ─────────────────────────────────────────────────────────

    @Test
    void approves_valid_credit_card_payment() {
        PaymentRequest req = new PaymentRequest(
                "user-1", "ORD-001", Money.of(199.99),
                PaymentMethod.CREDIT_CARD, "tok_visa_valid");

        PaymentResult result = service.processPayment(req);

        assertTrue(result.success());
        assertNotNull(result.transactionId());
        assertEquals(PaymentMethod.CREDIT_CARD, result.method());
    }

    @Test
    void approves_upi_payment() {
        PaymentRequest req = new PaymentRequest(
                "user-2", "ORD-002", Money.of(350.00),
                PaymentMethod.UPI, "user@okaxis");

        PaymentResult result = service.processPayment(req);

        assertTrue(result.success());
    }

    @Test
    void approves_cash_on_delivery_without_token() {
        PaymentRequest req = PaymentRequest.cashOnDelivery("user-3", "ORD-003", Money.of(120.00));

        PaymentResult result = service.processPayment(req);

        assertTrue(result.success());
        assertEquals(PaymentMethod.CASH_ON_DELIVERY, result.method());
    }

    @Test
    void declines_zero_amount() {
        PaymentRequest req = new PaymentRequest(
                "user-4", "ORD-004", Money.of(0),
                PaymentMethod.DEBIT_CARD, "tok_debit");

        PaymentResult result = service.processPayment(req);

        assertFalse(result.success());
        assertNull(result.transactionId());
        assertTrue(result.message().contains("positive"));
    }

    @Test
    void declines_negative_amount() {
        PaymentRequest req = new PaymentRequest(
                "user-5", "ORD-005", Money.of(-50),
                PaymentMethod.WALLET, "wallet-abc");

        assertFalse(service.processPayment(req).success());
    }

    @Test
    void declines_amount_exceeding_limit() {
        PaymentRequest req = new PaymentRequest(
                "user-6", "ORD-006", Money.of(15000),
                PaymentMethod.CREDIT_CARD, "tok_high_limit");

        PaymentResult result = service.processPayment(req);

        assertFalse(result.success());
        assertTrue(result.message().contains("limit"));
    }

    @Test
    void declines_force_fail_token() {
        PaymentRequest req = new PaymentRequest(
                "user-7", "ORD-007", Money.of(99),
                PaymentMethod.CREDIT_CARD, "fail");

        assertFalse(service.processPayment(req).success());
    }

    // ── refund ─────────────────────────────────────────────────────────────────

    @Test
    void refund_succeeds_for_approved_transaction() {
        PaymentRequest req = new PaymentRequest(
                "user-8", "ORD-008", Money.of(250),
                PaymentMethod.CREDIT_CARD, "tok_refundable");

        String txnId = service.processPayment(req).transactionId();
        PaymentResult refund = service.refund(txnId, Money.of(250));

        assertTrue(refund.success());
        assertNotNull(refund.transactionId());
    }

    @Test
    void refund_fails_for_unknown_transaction() {
        PaymentResult refund = service.refund("TXN-doesnotexist", Money.of(100));

        assertFalse(refund.success());
        assertTrue(refund.message().contains("not found"));
    }

    @Test
    void refund_fails_when_amount_exceeds_original() {
        PaymentRequest req = new PaymentRequest(
                "user-9", "ORD-009", Money.of(100),
                PaymentMethod.CREDIT_CARD, "tok_small");

        String txnId = service.processPayment(req).transactionId();
        PaymentResult refund = service.refund(txnId, Money.of(200));

        assertFalse(refund.success());
        assertTrue(refund.message().contains("exceeds"));
    }

    @Test
    void refund_fails_for_already_refunded_transaction() {
        PaymentRequest req = new PaymentRequest(
                "user-10", "ORD-010", Money.of(75),
                PaymentMethod.UPI, "user@paytm");

        String txnId = service.processPayment(req).transactionId();
        service.refund(txnId, Money.of(75));           // first refund
        PaymentResult second = service.refund(txnId, Money.of(75)); // duplicate

        assertFalse(second.success());
        assertTrue(second.message().contains("already refunded"));
    }

    // ── backward-compat default method ────────────────────────────────────────

    @Test
    void legacy_two_arg_processPayment_still_works() {
        PaymentResult result = service.processPayment("user-legacy", Money.of(49.99));

        assertTrue(result.success());
    }
}
