package org.shopwise.com.repository;

import org.shopwise.com.entity.InventoryStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;


import java.util.Optional;

@Repository
public interface InventoryStockRepository
        extends JpaRepository<InventoryStock, Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM InventoryStock i
        WHERE i.productId = :productId
    """)
    Optional<InventoryStock> findByProductIdForUpdate( @Param("productId") Long productId );

    @Modifying
    @Query("""
        UPDATE InventoryStock i
        SET i.availableQuantity =
            i.availableQuantity - :quantity
        WHERE i.productId = :productId
          AND i.availableQuantity >= :quantity
    """)
    int reserveStock(
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );

}
