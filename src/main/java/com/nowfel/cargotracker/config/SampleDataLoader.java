package com.nowfel.cargotracker.config;

import com.nowfel.cargotracker.dto.CreateShipmentRequest;
import com.nowfel.cargotracker.dto.StatusUpdateRequest;
import com.nowfel.cargotracker.model.Shipment;
import com.nowfel.cargotracker.model.ShipmentStatus;
import com.nowfel.cargotracker.service.ShipmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Seeds a few shipments on startup so the API has something to show. */
@Component
@ConditionalOnProperty(name = "app.sample-data", havingValue = "true")
public class SampleDataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleDataLoader.class);
    private final ShipmentService service;

    public SampleDataLoader(ShipmentService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {
        Shipment a = service.create(new CreateShipmentRequest("YYZ", "YVR", new BigDecimal("1250.50"), "Maple Electronics"));
        service.updateStatus(a.getTrackingNumber(), new StatusUpdateRequest(ShipmentStatus.RECEIVED, "YYZ", "Received at Mississauga hub"));
        service.updateStatus(a.getTrackingNumber(), new StatusUpdateRequest(ShipmentStatus.LOADED, "YYZ", "Loaded on flight W8 101"));
        service.updateStatus(a.getTrackingNumber(), new StatusUpdateRequest(ShipmentStatus.IN_TRANSIT, "YYZ", "Departed"));

        Shipment b = service.create(new CreateShipmentRequest("YHM", "YYC", new BigDecimal("430.00"), "Northern Pharma"));
        service.updateStatus(b.getTrackingNumber(), new StatusUpdateRequest(ShipmentStatus.RECEIVED, "YHM", null));

        service.create(new CreateShipmentRequest("YUL", "YHZ", new BigDecimal("88.25"), "Atlantic Seafood Co"));

        log.info("Loaded sample shipments. Try GET /api/shipments/{}", a.getTrackingNumber());
    }
}
