package com.chien.inventoryservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "book_copies")
public class BookCopy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String isbn;

    @Column(unique = true, nullable = false)
    private String copyId;         // BC-001, BC-002...

    @Column(unique = true)
    private String barcode;        // 893504690001

    private String location;       // Kệ A1

    @Enumerated(EnumType.STRING)
    private CopyStatus status = CopyStatus.AVAILABLE;

    private LocalDateTime acquiredAt = LocalDateTime.now();

    public enum CopyStatus {
        AVAILABLE, SOLD, DAMAGED, LOST
    }
}
