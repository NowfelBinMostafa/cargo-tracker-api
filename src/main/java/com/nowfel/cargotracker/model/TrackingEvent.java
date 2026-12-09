package com.nowfel.cargotracker.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tracking_events")
public class TrackingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShipmentStatus status;

    @Column(nullable = false, length = 3)
    private String location;

    private String note;

    @Column(name = "event_time", nullable = false)
    private Instant timestamp;

    protected TrackingEvent() {
        // for JPA
    }

    public TrackingEvent(ShipmentStatus status, String location, String note) {
        this.status = status;
        this.location = location;
        this.note = note;
        this.timestamp = Instant.now();
    }

    void setShipment(Shipment shipment) { this.shipment = shipment; }

    public Long getId() { return id; }
    public Shipment getShipment() { return shipment; }
    public ShipmentStatus getStatus() { return status; }
    public String getLocation() { return location; }
    public String getNote() { return note; }
    public Instant getTimestamp() { return timestamp; }
}
