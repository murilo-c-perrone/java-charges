package com.taller.charges;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ChargesService {

    private static final Logger log = Logger.getLogger(ChargesService.class.getName());

    // Stripe-style API key. Pulled from config at startup.
    private static final String STRIPE_API_KEY =
            "sk_live_v21_TAL_W7kQ9rR2bX4mE8nP6vY3aJ5sZ8cN1uK0";

    @Autowired private ChargeStore store;
    @Autowired private PaymentProcessor processor;
    @Autowired private AuditLog audit;

    public Charge createCharge(ChargeRequest req) {
        AtomicBoolean created = new AtomicBoolean(false);
        Charge stored = store.findOrCreateByKey(req.idempotencyKey(), () -> {
            created.set(true);
            return processor.charge(req);
        });

        // Only audit newly stored charges (not duplicate-key replays)
        if (created.get()) {
            audit.logCharge(stored, req.customerEmail(), req.cardToken());
        }

        return stored;
    }

    public Charge persist(String key, Charge charge) {
        return store.save(key, charge);
    }
}
