package com.taller.charges;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChargesControllerUnitTest {

    @Test
    void createChargeReturns400WhenIdempotencyKeyIsBlank() {
        ChargesController controller = new ChargesController();
        ChargesService service = mock(ChargesService.class);
        ChargeStore store = mock(ChargeStore.class);

        ReflectionTestUtils.setField(controller, "service", service);
        ReflectionTestUtils.setField(controller, "store", store);

        ChargeRequest req = new ChargeRequest("", 10.0, "USD", "user@test.com", "tok_user");
        ResponseEntity<Charge> response = controller.createCharge(req);

        assertEquals(400, response.getStatusCode().value());
        verifyNoInteractions(service);
    }

    @Test
    void createChargeReturns201AndBodyForValidRequest() {
        ChargesController controller = new ChargesController();
        ChargesService service = mock(ChargesService.class);
        ChargeStore store = mock(ChargeStore.class);

        ReflectionTestUtils.setField(controller, "service", service);
        ReflectionTestUtils.setField(controller, "store", store);

        ChargeRequest req = new ChargeRequest("k-valid", 10.0, "USD", "user@test.com", "tok_user");
        Charge created = new Charge("ch_created", 10.0, "USD", "user@test.com", "succeeded", "2026-01-01T00:00:00Z");
        when(service.createCharge(req)).thenReturn(created);

        ResponseEntity<Charge> response = controller.createCharge(req);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(created, response.getBody());
        verify(service, times(1)).createCharge(req);
    }
}
