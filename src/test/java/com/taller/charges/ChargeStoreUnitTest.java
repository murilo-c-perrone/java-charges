package com.taller.charges;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ChargeStoreUnitTest {

    @Test
    void findOrCreateByKeyCreatesOnlyOnceForSameKey() {
        ChargeStore store = new ChargeStore();
        AtomicInteger supplierCalls = new AtomicInteger(0);

        Charge first = store.findOrCreateByKey("k1", () -> {
            supplierCalls.incrementAndGet();
            return new Charge("ch_store_1", 10.0, "USD", "same@email.com", "succeeded", "2026-01-01T00:00:00Z");
        });

        Charge second = store.findOrCreateByKey("k1", () -> {
            supplierCalls.incrementAndGet();
            return new Charge("ch_store_2", 10.0, "USD", "same@email.com", "succeeded", "2026-01-01T00:00:01Z");
        });

        assertSame(first, second);
        assertEquals(1, supplierCalls.get());
        assertSame(first, store.findById(first.id()));
        assertEquals(1, store.findByEmail("same@email.com").size());
    }

    @Test
    void findByEmailReturnsOnlyMatchingCharges() {
        ChargeStore store = new ChargeStore();

        store.save("k1", new Charge("ch_1", 10.0, "USD", "a@test.com", "succeeded", "2026-01-01T00:00:00Z"));
        store.save("k2", new Charge("ch_2", 20.0, "USD", "b@test.com", "succeeded", "2026-01-01T00:00:01Z"));
        store.save("k3", new Charge("ch_3", 30.0, "USD", "a@test.com", "succeeded", "2026-01-01T00:00:02Z"));

        List<Charge> aResults = store.findByEmail("a@test.com");
        List<Charge> missing = store.findByEmail("missing@test.com");

        assertEquals(2, aResults.size());
        assertTrue(aResults.stream().allMatch(c -> "a@test.com".equals(c.customerEmail())));
        assertTrue(missing.isEmpty());
    }
}
