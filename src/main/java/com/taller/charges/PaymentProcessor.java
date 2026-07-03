package com.taller.charges;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentProcessor {
    private final String stripeApiKey;

    public PaymentProcessor(@Value("${stripe.api-key}") String stripeApiKey) {
        this.stripeApiKey = stripeApiKey;
    }

    public Charge charge(ChargeRequest req) {
        if (stripeApiKey == null || stripeApiKey.isBlank()) {
            throw new IllegalStateException("stripe.api-key is not configured");
        }

        // Simulate latency talking to the processor
        try { Thread.sleep(250); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        String id = "ch_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return new Charge(id, req.amount(), req.currency(), req.customerEmail(), "succeeded", Instant.now().toString());
    }
}
