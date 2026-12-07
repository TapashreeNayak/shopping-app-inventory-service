package org.shopwise.com.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.shopwise.com.entity.InventoryOutboxEvent;
import org.shopwise.com.entity.InventoryProcessedEvent;
import org.shopwise.com.entity.InventoryReservation;

import org.shopwise.com.event.OrderCreatedEvent;
import org.shopwise.com.event.InventoryResponseEvent;

import org.shopwise.com.repository.InventoryOutboxRepository;
import org.shopwise.com.repository.InventoryProcessedEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InventoryEventProcessingService {

    private final InventoryProcessedEventRepository processedEventRepository;
    private final InventoryOutboxRepository outboxRepository;
    private final InventoryReservationService reservationService;
    private final ObjectMapper objectMapper;

    public InventoryEventProcessingService(
            InventoryProcessedEventRepository processedEventRepository,
            InventoryOutboxRepository outboxRepository,
            InventoryReservationService reservationService,
            ObjectMapper objectMapper) {

        this.processedEventRepository = processedEventRepository;
        this.outboxRepository = outboxRepository;
        this.reservationService = reservationService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public boolean processOrderCreatedEvent(
            String eventId,
            OrderCreatedEvent event) {

        // 1. Validate the incoming event ID.
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException(
                    "Kafka event ID cannot be null or blank"
            );
        }

        // 2. Check whether this event was already processed.
        if (processedEventRepository.existsById(eventId)) {

            System.out.println(
                    "Duplicate event ignored. Event ID: " + eventId
            );

            return false;
        }

        // 3. Register the event in the Inbox.
        InventoryProcessedEvent processedEvent =
                new InventoryProcessedEvent(
                        eventId,
                        "OrderCreatedEvent",
                        "ORDER",
                        event.getOrderId().toString()
                );

        processedEventRepository.save(processedEvent);

        // 4. Reserve inventory or record a rejection.
        InventoryReservation reservation =
                reservationService.reserveInventory(event);

        // 5. Construct the inventory response.
        InventoryResponseEvent response =
                new InventoryResponseEvent();

        response.setOrderId(event.getOrderId());
        response.setOrderNumber(event.getOrderNumber());

        response.setReservationStatus(
                reservation.getReservationStatus()
        );

        response.setProcessedAt(LocalDateTime.now());

        if ("RESERVED".equals(
                reservation.getReservationStatus())) {

            response.setMessage(
                    "Inventory successfully reserved."
            );

        } else {

            response.setMessage(
                    "Inventory reservation rejected. "
                            + "Insufficient stock."
            );
        }

        // 6. Serialize the response.
        String payload;

        try {
            payload = objectMapper.writeValueAsString(response);

        } catch (JsonProcessingException ex) {

            throw new IllegalStateException(
                    "Failed to serialize InventoryResponseEvent",
                    ex
            );
        }

        // 7. Create the Inventory Outbox event.
        InventoryOutboxEvent outboxEvent =
                new InventoryOutboxEvent(
                        UUID.randomUUID().toString(),
                        "INVENTORY",
                        event.getOrderId().toString(),
                        "InventoryResponseEvent",
                        payload
                );

        // 8. Persist the Outbox event.
        outboxRepository.save(outboxEvent);

        System.out.println(
                "Inventory event processed successfully. "
                        + "Event ID: " + eventId
                        + ", Order ID: " + event.getOrderId()
                        + ", Reservation Status: "
                        + reservation.getReservationStatus()
        );

        return true;
    }
}

