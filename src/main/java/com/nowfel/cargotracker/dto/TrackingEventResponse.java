package com.nowfel.cargotracker.dto;

import com.nowfel.cargotracker.model.ShipmentStatus;
import com.nowfel.cargotracker.model.TrackingEvent;

import java.time.Instant;

public record TrackingEventResponse(
        ShipmentStatus status,
        String location,
        String note,
        Instant timestamp
) {
    public static TrackingEventResponse from(TrackingEvent e) {
        return new TrackingEventResponse(e.getStatus(), e.getLocation(), e.getNote(), e.getTimestamp());
    }
}
