package org.shopwise.com.messages;


import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;

import org.shopwise.com.event.OrderCreatedEvent;
import org.shopwise.com.service.InventoryEventProcessingService;
import org.shopwise.com.utils.KafkaConfigProperties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class InventoryKafkaConsumer {

    private static final Logger logger =
            LoggerFactory.getLogger(InventoryKafkaConsumer.class);

    private static final String EVENT_ID_HEADER = "eventId";

    private final InventoryEventProcessingService processingService;

    public InventoryKafkaConsumer(
            InventoryEventProcessingService processingService) {

        this.processingService = processingService;
    }

    @KafkaListener(
            topics = KafkaConfigProperties.ORDER_CREATED_TOPIC,
            groupId = KafkaConfigProperties.INVENTORY_SERVICE_GROUP
    )
    public void consumeOrderCreatedEvent(
            ConsumerRecord<String, OrderCreatedEvent> record,
            Acknowledgment acknowledgment) {

        // 1. Extract event ID from Kafka headers.
        Header eventIdHeader =
                record.headers().lastHeader(EVENT_ID_HEADER);

        if (eventIdHeader == null) {
            throw new IllegalArgumentException(
                    "Missing eventId header in OrderCreatedEvent"
            );
        }

        String eventId = new String(
                eventIdHeader.value(),
                StandardCharsets.UTF_8
        );

        // 2. Extract the event payload.
        OrderCreatedEvent event = record.value();

        if (event == null) {
            throw new IllegalArgumentException(
                    "Received empty OrderCreatedEvent"
            );
        }

        logger.info(
                "Received OrderCreatedEvent. Event ID: {}, Order ID: {}, "
                        + "Topic: {}, Partition: {}, Offset: {}, "
                        + "TraceId: {}, SpanId: {}",
                eventId,
                event.getOrderId(),
                record.topic(),
                record.partition(),
                record.offset(),
                MDC.get("traceId"),
                MDC.get("spanId")
        );

        // 3. Process the event.
        // The transactional service commits before returning.
        boolean processed =
                processingService.processOrderCreatedEvent(
                        eventId,
                        event
                );

        // 4. Acknowledge only after successful processing.
        // Duplicate events are also acknowledged because the
        // original event has already been committed to the Inbox.
        acknowledgment.acknowledge();

        if (processed) {
            logger.info(
                    "OrderCreatedEvent processed and acknowledged. "
                            + "Event ID: {}, Order ID: {}",
                    eventId,
                    event.getOrderId()
            );
        } else {
            logger.info(
                    "Duplicate OrderCreatedEvent ignored and acknowledged. "
                            + "Event ID: {}, Order ID: {}",
                    eventId,
                    event.getOrderId()
            );
        }
    }
}
