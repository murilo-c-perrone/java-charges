package com.taller.charges;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentProcessorUnitTest {

    @Test
    void chargeThrowsWhenStripeApiKeyIsBlank() {
        PaymentProcessor processor = new PaymentProcessor(" ");
        ChargeRequest req = new ChargeRequest("k1", 9.99, "USD", "x@test.com", "tok_x");

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> processor.charge(req));
        assertEquals("stripe.api-key is not configured", ex.getMessage());
    }

    @Test
    void chargeSucceedsWhenStripeApiKeyIsPresent() {
        PaymentProcessor processor = new PaymentProcessor("sk_test_123");
        ChargeRequest req = new ChargeRequest("k2", 15.5, "USD", "ok@test.com", "tok_ok");

        Charge result = processor.charge(req);

        assertNotNull(result);
        assertTrue(result.id().startsWith("ch_"));
        assertEquals("succeeded", result.status());
        assertEquals(req.amount(), result.amount());
        assertEquals(req.currency(), result.currency());
        assertEquals(req.customerEmail(), result.customerEmail());
    }
}
