package com.nowfel.cargotracker;

import com.nowfel.cargotracker.model.ShipmentStatus;
import com.nowfel.cargotracker.service.TrackingNumberGenerator;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static com.nowfel.cargotracker.model.ShipmentStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class ShipmentStatusTest {

    @Test
    void normalFlowIsAllowed() {
        assertTrue(BOOKED.canMoveTo(RECEIVED));
        assertTrue(RECEIVED.canMoveTo(LOADED));
        assertTrue(LOADED.canMoveTo(IN_TRANSIT));
        assertTrue(IN_TRANSIT.canMoveTo(ARRIVED));
        assertTrue(ARRIVED.canMoveTo(DELIVERED));
    }

    @Test
    void skippingStepsIsRejected() {
        assertFalse(BOOKED.canMoveTo(DELIVERED));
        assertFalse(BOOKED.canMoveTo(IN_TRANSIT));
        assertFalse(IN_TRANSIT.canMoveTo(CANCELLED));
    }

    @Test
    void finalStatusesHaveNoNextStep() {
        assertTrue(DELIVERED.isFinal());
        assertTrue(CANCELLED.isFinal());
        assertFalse(EXCEPTION.isFinal());
        for (ShipmentStatus s : ShipmentStatus.values()) {
            assertFalse(DELIVERED.canMoveTo(s));
        }
    }

    @RepeatedTest(50)
    void generatedTrackingNumbersAreValid() {
        String tn = new TrackingNumberGenerator().next();
        assertTrue(TrackingNumberGenerator.isValid(tn), tn);
    }

    @Test
    void wrongCheckDigitIsDetected() {
        // 1234567 % 7 == 5, so CJ12345675 is valid and CJ12345676 is not
        assertTrue(TrackingNumberGenerator.isValid("CJ12345675"));
        assertFalse(TrackingNumberGenerator.isValid("CJ12345676"));
        assertFalse(TrackingNumberGenerator.isValid("XX12345671"));
        assertFalse(TrackingNumberGenerator.isValid(null));
    }
}
