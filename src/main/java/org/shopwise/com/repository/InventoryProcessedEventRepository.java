package org.shopwise.com.repository;

import org.shopwise.com.entity.InventoryProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryProcessedEventRepository  extends
        JpaRepository<InventoryProcessedEvent, String> {
}
