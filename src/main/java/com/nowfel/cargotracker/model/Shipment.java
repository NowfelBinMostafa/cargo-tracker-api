package com.nowfel.cargotracker.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipments")
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String trackingNumber;

    @Column(nullable = false, length = 3)
    private String origin;

    @Column(nullable = false, length = 3)
    private String destination;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal weightKg;

    @Column(nullable = false)
    private String shipper;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("timestamp ASC")
    private List<TrackingEvent> events = new ArrayList<>();

    protected Shipment() {
        // for JPA
    }

    public Shipment(String trackingNumber, String origin, String destination,
                    BigDecimal weightKg, String shipper) {
        this.trackingNumber = trackingNumber;
        this.origin = origin;
        this.destination = destination;
        this.weightKg = weightKg;
        this.shipper = shipper;
        this.status = ShipmentStatus.BOOKED;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void addEvent(TrackingEvent event) {
        events.add(event);
        event.setShipment(this);
    }

    public void changeStatus(ShipmentStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public BigDecimal getWeightKg() { return weightKg; }
    public String getShipper() { return shipper; }
    public ShipmentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<TrackingEvent> getEvents() { return events; }
}
