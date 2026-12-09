package com.nowfel.cargotracker.dto;

import com.nowfel.cargotracker.model.Shipment;
import com.nowfel.cargotracker.model.ShipmentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public record ShipmentResponse(
        String trackingNumber,
        String origin,
        String destination,
        BigDecimal weightKg,
        String shipper,
        ShipmentStatus status,
        Set<ShipmentStatus> allowedNextStatuses,
        Instant createdAt,
        Instant updatedAt
) {
    public static ShipmentResponse from(Shipment s) {
        return new ShipmentResponse(
                s.getTrackingNumber(),
                s.getOrigin(),
                s.getDestination(),
                s.getWeightKg(),
                s.getShipper(),
                s.getStatus(),
                s.getStatus().nextStatuses(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
