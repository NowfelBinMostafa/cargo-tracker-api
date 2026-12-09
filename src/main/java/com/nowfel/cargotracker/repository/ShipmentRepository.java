package com.nowfel.cargotracker.repository;

import com.nowfel.cargotracker.model.Shipment;
import com.nowfel.cargotracker.model.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    boolean existsByTrackingNumber(String trackingNumber);

    long countByStatus(ShipmentStatus status);

    @Query("""
            SELECT s FROM Shipment s
            WHERE (:status IS NULL OR s.status = :status)
              AND (:origin IS NULL OR s.origin = :origin)
              AND (:destination IS NULL OR s.destination = :destination)
            ORDER BY s.createdAt DESC
            """)
    List<Shipment> search(@Param("status") ShipmentStatus status,
                          @Param("origin") String origin,
                          @Param("destination") String destination);
}
