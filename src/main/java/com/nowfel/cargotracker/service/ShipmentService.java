package com.nowfel.cargotracker.service;

import com.nowfel.cargotracker.dto.CreateShipmentRequest;
import com.nowfel.cargotracker.dto.StatusUpdateRequest;
import com.nowfel.cargotracker.exception.InvalidShipmentException;
import com.nowfel.cargotracker.exception.ShipmentNotFoundException;
import com.nowfel.cargotracker.model.Shipment;
import com.nowfel.cargotracker.model.ShipmentStatus;
import com.nowfel.cargotracker.model.TrackingEvent;
import com.nowfel.cargotracker.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional
public class ShipmentService {

    private final ShipmentRepository repository;
    private final TrackingNumberGenerator generator;

    public ShipmentService(ShipmentRepository repository, TrackingNumberGenerator generator) {
        this.repository = repository;
        this.generator = generator;
    }

    public Shipment create(CreateShipmentRequest req) {
        String origin = normalize(req.origin());
        String destination = normalize(req.destination());
        if (origin.equals(destination)) {
            throw new InvalidShipmentException("Origin and destination must be different airports");
        }

        String trackingNumber;
        do {
            trackingNumber = generator.next();
        } while (repository.existsByTrackingNumber(trackingNumber));

        Shipment shipment = new Shipment(trackingNumber, origin, destination,
                req.weightKg(), req.shipper().trim());
        shipment.addEvent(new TrackingEvent(ShipmentStatus.BOOKED, origin, "Shipment booked"));
        return repository.save(shipment);
    }

    @Transactional(readOnly = true)
    public Shipment get(String trackingNumber) {
        String tn = trackingNumber.toUpperCase(Locale.ROOT);
        if (!TrackingNumberGenerator.isValid(tn)) {
            throw new InvalidShipmentException("Invalid tracking number format or check digit: " + trackingNumber);
        }
        return repository.findByTrackingNumber(tn)
                .orElseThrow(() -> new ShipmentNotFoundException(trackingNumber));
    }

    @Transactional(readOnly = true)
    public List<Shipment> search(ShipmentStatus status, String origin, String destination) {
        return repository.search(status,
                origin == null ? null : normalize(origin),
                destination == null ? null : normalize(destination));
    }

    public Shipment updateStatus(String trackingNumber, StatusUpdateRequest req) {
        Shipment shipment = get(trackingNumber);
        ShipmentStatus current = shipment.getStatus();
        ShipmentStatus next = req.status();

        if (!current.canMoveTo(next)) {
            throw new InvalidShipmentException(
                    "Cannot move shipment from " + current + " to " + next
                            + ". Allowed next statuses: " + current.nextStatuses());
        }

        String location = normalize(req.location());
        if (next == ShipmentStatus.DELIVERED && !location.equals(shipment.getDestination())) {
            throw new InvalidShipmentException(
                    "A shipment can only be delivered at its destination (" + shipment.getDestination() + ")");
        }

        shipment.changeStatus(next);
        shipment.addEvent(new TrackingEvent(next, location, req.note()));
        return shipment;
    }

    @Transactional(readOnly = true)
    public List<TrackingEvent> history(String trackingNumber) {
        // Copy inside the transaction so the lazy collection is loaded before it leaves the service
        return List.copyOf(get(trackingNumber).getEvents());
    }

    @Transactional(readOnly = true)
    public Map<ShipmentStatus, Long> countsByStatus() {
        Map<ShipmentStatus, Long> counts = new EnumMap<>(ShipmentStatus.class);
        for (ShipmentStatus s : ShipmentStatus.values()) {
            counts.put(s, repository.countByStatus(s));
        }
        return counts;
    }

    private static String normalize(String airportCode) {
        return airportCode.trim().toUpperCase(Locale.ROOT);
    }
}
