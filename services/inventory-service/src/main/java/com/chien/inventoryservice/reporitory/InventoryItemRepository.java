package com.chien.inventoryservice.reporitory;

import com.chien.inventoryservice.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);
}
