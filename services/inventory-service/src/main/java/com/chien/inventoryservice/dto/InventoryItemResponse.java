package com.chien.inventoryservice.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class InventoryItemResponse {
    private int totalQuantity;
    private int availableQuantity;
    private int soldQuantity;
    private int damagedQuantity;
}
