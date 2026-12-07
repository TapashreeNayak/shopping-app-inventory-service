package org.shopwise.com.service;

import org.shopwise.com.entity.InventoryReservation;
import org.shopwise.com.event.OrderCreatedEvent;
import org.shopwise.com.repository.InventoryReservationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class InventoryReservationService {

    private final InventoryReservationRepository reservationRepository;
    private final InventoryStockService stockService;

    public InventoryReservationService(
            InventoryReservationRepository reservationRepository,
            InventoryStockService stockService) {

        this.reservationRepository = reservationRepository;
        this.stockService = stockService;
    }

    public InventoryReservation reserveInventory(
            OrderCreatedEvent event) {

        // Business-level duplicate protection.
        var existing = reservationRepository.findByOrderId(
                event.getOrderId()
        );

        if (existing.isPresent()) {
            return existing.get();
        }

        boolean stockAvailable = stockService.deductStock(event);

        InventoryReservation reservation =
                new InventoryReservation();

        reservation.setOrderId(event.getOrderId());
        reservation.setOrderNumber(event.getOrderNumber());

        reservation.setReservationStatus(
                stockAvailable ? "RESERVED" : "REJECTED"
        );

        reservation.setCreatedAt(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }
}
