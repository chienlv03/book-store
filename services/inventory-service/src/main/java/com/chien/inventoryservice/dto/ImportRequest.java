package com.chien.inventoryservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImportRequest {
    private String isbn;
    private int quantity;
    private String location;
}
