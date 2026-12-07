package org.shopwise.com.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "INVENTORY_PROCESSED_EVENTS")
public class InventoryProcessedEvent {

    @Id
    @Column(name = "EVENT_ID", nullable = false, length = 36)
    private String eventId;

    @Column(name = "EVENT_TYPE", nullable = false, length = 100)
    private String eventType;

    @Column(name = "AGGREGATE_TYPE", nullable = false, length = 50)
    private String aggregateType;

    @Column(name = "AGGREGATE_ID", nullable = false, length = 100)
    private String aggregateId;

    @Column(
            name = "PROCESSED_AT",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime processedAt;

    protected InventoryProcessedEvent() {
    }

    public InventoryProcessedEvent(
            String eventId,
            String eventType,
            String aggregateType,
            String aggregateId) {

        this.eventId = eventId;
        this.eventType = eventType;
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getAggregateType() {
        return aggregateType;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }
}

