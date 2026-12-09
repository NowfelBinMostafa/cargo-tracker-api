package com.nowfel.cargotracker.controller;

import com.nowfel.cargotracker.dto.CreateShipmentRequest;
import com.nowfel.cargotracker.dto.ShipmentResponse;
import com.nowfel.cargotracker.dto.StatusUpdateRequest;
import com.nowfel.cargotracker.dto.TrackingEventResponse;
import com.nowfel.cargotracker.model.Shipment;
import com.nowfel.cargotracker.model.ShipmentStatus;
import com.nowfel.cargotracker.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    private final ShipmentService service;

    public ShipmentController(ShipmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ShipmentResponse> create(@Valid @RequestBody CreateShipmentRequest request) {
        Shipment created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{trackingNumber}")
                .buildAndExpand(created.getTrackingNumber())
                .toUri();
        return ResponseEntity.created(location).body(ShipmentResponse.from(created));
    }

    @GetMapping
    public List<ShipmentResponse> search(@RequestParam(required = false) ShipmentStatus status,
                                         @RequestParam(required = false) String origin,
                                         @RequestParam(required = false) String destination) {
        return service.search(status, origin, destination).stream()
                .map(ShipmentResponse::from)
                .toList();
    }

    @GetMapping("/stats")
    public Map<ShipmentStatus, Long> stats() {
        return service.countsByStatus();
    }

    @GetMapping("/{trackingNumber}")
    public ShipmentResponse get(@PathVariable String trackingNumber) {
        return ShipmentResponse.from(service.get(trackingNumber));
    }

    @PatchMapping("/{trackingNumber}/status")
    public ShipmentResponse updateStatus(@PathVariable String trackingNumber,
                                         @Valid @RequestBody StatusUpdateRequest request) {
        return ShipmentResponse.from(service.updateStatus(trackingNumber, request));
    }

    @GetMapping("/{trackingNumber}/events")
    public List<TrackingEventResponse> events(@PathVariable String trackingNumber) {
        return service.history(trackingNumber).stream()
                .map(TrackingEventResponse::from)
                .toList();
    }
}
