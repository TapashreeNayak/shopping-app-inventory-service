package org.shopwise.com.repository;

import org.shopwise.com.entity.InventoryProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryProcessedEventRepository  extends
        JpaRepository<InventoryProcessedEvent, String> {
}
