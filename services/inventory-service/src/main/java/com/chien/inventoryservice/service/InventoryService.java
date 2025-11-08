package com.chien.inventoryservice.service;

import com.chien.inventoryservice.dto.InventoryItemResponse;
import com.chien.inventoryservice.reporitory.InventoryItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryItemRepository itemRepo;

    public InventoryItemResponse getInventoryItemByIsbn(String isbn) {
        return itemRepo.findByIsbn(isbn)
                .map(item -> InventoryItemResponse.builder()
                        .totalQuantity(item.getTotalQuantity())
                        .availableQuantity(item.getAvailableQuantity())
                        .soldQuantity(item.getSoldQuantity())
                        .damagedQuantity(item.getDamagedQuantity())
                        .build())
                .orElseThrow(() -> new RuntimeException("Inventory item not found for ISBN: " + isbn));
    }
}
