package com.nowfel.cargotracker.model;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Lifecycle of an air cargo shipment.
 * Each status knows which statuses it is allowed to move to next,
 * so invalid jumps (e.g. BOOKED straight to DELIVERED) are rejected.
 */
public enum ShipmentStatus {
    BOOKED,
    RECEIVED,
    LOADED,
    IN_TRANSIT,
    ARRIVED,
    OUT_FOR_DELIVERY,
    DELIVERED,
    EXCEPTION,
    CANCELLED;

    private static final Map<ShipmentStatus, Set<ShipmentStatus>> ALLOWED = Map.of(
            BOOKED, EnumSet.of(RECEIVED, CANCELLED),
            RECEIVED, EnumSet.of(LOADED, CANCELLED, EXCEPTION),
            LOADED, EnumSet.of(IN_TRANSIT, EXCEPTION),
            IN_TRANSIT, EnumSet.of(ARRIVED, EXCEPTION),
            ARRIVED, EnumSet.of(OUT_FOR_DELIVERY, DELIVERED, EXCEPTION),
            OUT_FOR_DELIVERY, EnumSet.of(DELIVERED, EXCEPTION),
            EXCEPTION, EnumSet.of(LOADED, IN_TRANSIT, ARRIVED, OUT_FOR_DELIVERY, CANCELLED),
            DELIVERED, EnumSet.noneOf(ShipmentStatus.class),
            CANCELLED, EnumSet.noneOf(ShipmentStatus.class)
    );

    public boolean canMoveTo(ShipmentStatus next) {
        return ALLOWED.get(this).contains(next);
    }

    public Set<ShipmentStatus> nextStatuses() {
        return ALLOWED.get(this);
    }

    public boolean isFinal() {
        return ALLOWED.get(this).isEmpty();
    }
}
