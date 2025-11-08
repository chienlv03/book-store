package com.chien.inventoryservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RemoveRequest {
    private String isbn;
    private int quantity;
    private String reason; // DAMAGED or LOST
}
