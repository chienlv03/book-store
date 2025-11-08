package com.chien.inventoryservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "rental_records")
public class RentalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String isbn;
    private String userId;
    private String copyId;
    private String action; // RENT, RETURN
    private int quantity;
    private String note;
    private LocalDateTime actionDate = LocalDateTime.now();
}