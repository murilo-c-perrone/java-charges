package com.taller.charges;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class ChargesServiceUnitTest {

    @Test
    void createChargeIsIdempotentForSameKey() {
        ChargesService service = new ChargesService();
        ChargeStore store = new ChargeStore();
        PaymentProcessor processor = mock(PaymentProcessor.class);
        AuditLog audit = mock(AuditLog.class);

        ReflectionTestUtils.setField(service, "store", store);
        ReflectionTestUtils.setField(service, "processor", processor);
        ReflectionTestUtils.setField(service, "audit", audit);

        ChargeRequest req = new ChargeRequest(
                "same-key",
                12.5,
                "USD",
                "unit@test.com",
                "tok_unit"
        );
        Charge processed = new Charge(
                "ch_unit_1",
                req.amount(),
                req.currency(),
                req.customerEmail(),
                "succeeded",
                "2026-01-01T00:00:00Z"
        );

        when(processor.charge(req)).thenReturn(processed);

        Charge first = service.createCharge(req);
        Charge second = service.createCharge(req);

        assertSame(first, second);
        verify(processor, times(1)).charge(req);
        verify(audit, times(1)).logCharge(first, req.customerEmail(), req.cardToken());
    }
}
