package com.chien.catalogservice.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookResponse {
    private String id;
    private String title;
    private List<String> authors;
    private String publisher;
    private Integer publicationYear;
    private List<String> genres;
    private Double price;
    private Double rentalPrice;
    private String description;
    private String isbn;
    private List<String> imageUrls;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;

    private int totalQuantity;
    private int availableQuantity;
    private int soldQuantity;
    private int damagedQuantity;
}
