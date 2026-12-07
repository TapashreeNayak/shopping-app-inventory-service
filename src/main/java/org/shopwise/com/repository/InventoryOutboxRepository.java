package org.shopwise.com.repository;

import org.shopwise.com.entity.InventoryOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryOutboxRepository
        extends JpaRepository<InventoryOutboxEvent, String> {
}
