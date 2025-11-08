package com.chien.catalogservice.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryItemResponse {
    private int totalQuantity;
    private int availableQuantity;
    private int soldQuantity;
    private int damagedQuantity;
}
