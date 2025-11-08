package com.chien.inventoryservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "inventory_items")
public class InventoryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String isbn;

    @Column(nullable = false)
    private int totalQuantity = 0;

    @Column(nullable = false)
    private int availableQuantity = 0;

    @Column(nullable = false)
    private int soldQuantity = 0;

    @Column(nullable = false)
    private int damagedQuantity = 0;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}