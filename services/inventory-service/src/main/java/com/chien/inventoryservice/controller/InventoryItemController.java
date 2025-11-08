package com.chien.inventoryservice.controller;

import com.chien.inventoryservice.dto.InventoryItemResponse;
import com.chien.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryItemController {

    private final InventoryService inventoryService;

    @GetMapping("/items/{isbn}")
    public ResponseEntity<InventoryItemResponse> getInventoryByIsbn(@PathVariable String isbn) {
        InventoryItemResponse response = inventoryService.getInventoryItemByIsbn(isbn);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
