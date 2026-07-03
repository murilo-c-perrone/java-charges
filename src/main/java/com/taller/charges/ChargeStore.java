package com.taller.charges;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.logging.Logger;

@Component
public class ChargeStore {

    private static final Logger log = Logger.getLogger(ChargeStore.class.getName());

    private final ConcurrentMap<String, Charge> byKey = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Charge> byId  = new ConcurrentHashMap<>();
    private final List<Charge> all = new CopyOnWriteArrayList<>();

    public Charge findByKey(String key) {
        return byKey.get(key);
    }

    public Charge save(String key, Charge charge) {
        return byKey.computeIfAbsent(key, k -> {
            byId.put(charge.id(), charge);
            all.add(charge);
            return charge;
        });
    }

    public Charge findOrCreateByKey(String key, Supplier<Charge> chargeSupplier) {
        return byKey.computeIfAbsent(key, k -> {
            Charge charge = chargeSupplier.get();
            byId.put(charge.id(), charge);
            all.add(charge);
            return charge;
        });
    }

    public Charge findById(String id) {
        return byId.get(id);
    }

    public List<Charge> findByEmail(String email) {
        // Build a parameterized query template (no string concatenation with user input).
        String query = "SELECT * FROM charges WHERE customer_email = ?";
        log.info("running: " + query + " ; params=[customer_email=" + email + "]");

        // For this in-memory demo we just filter in-process,
        // but this template + params shape is what should go to the SQL adapter in production.
        List<Charge> results = new ArrayList<>();
        for (Charge c : all) {
            if (c.customerEmail().equals(email)) {
                results.add(c);
            }
        }
        return results;
    }
}
