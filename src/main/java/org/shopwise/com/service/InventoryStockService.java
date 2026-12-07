package org.shopwise.com.service;

import org.shopwise.com.entity.InventoryStock;
import org.shopwise.com.event.OrderCreatedEvent;
import org.shopwise.com.event.OrderItemEvent;
import org.shopwise.com.repository.InventoryStockRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.TreeMap;

@Service
public class InventoryStockService {

    private final InventoryStockRepository stockRepository;

    public InventoryStockService(
            InventoryStockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public boolean deductStock(OrderCreatedEvent event) {

        // Aggregate quantities by product ID.
        // TreeMap ensures consistent locking order.
        Map<Long, Integer> requestedQuantities = new TreeMap<>();

        for (OrderItemEvent item : event.getItems()) {
            requestedQuantities.merge(
                    item.getProductId(),
                    item.getQuantity(),
                    Math::addExact
            );
        }

        // Phase 1: Lock and validate every requested product.
        for (Map.Entry<Long, Integer> entry
                : requestedQuantities.entrySet()) {

            InventoryStock stock = stockRepository
                    .findByProductIdForUpdate(entry.getKey())
                    .orElse(null);

            if (stock == null ||
                    stock.getAvailableQuantity() < entry.getValue()) {

                return false;
            }
        }

        // Phase 2: Deduct only after every product is validated.
        for (Map.Entry<Long, Integer> entry
                : requestedQuantities.entrySet()) {

            int updated = stockRepository.reserveStock(
                    entry.getKey(),
                    entry.getValue()
            );

            if (updated != 1) {
                throw new IllegalStateException(
                        "Stock deduction failed unexpectedly for product: "
                                + entry.getKey()
                );
            }
        }

        return true;
    }
}
