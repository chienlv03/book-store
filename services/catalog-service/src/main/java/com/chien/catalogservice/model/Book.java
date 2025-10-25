package com.chien.catalogservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "books")
public class Book {
    @Id
    private String id;

    @NotBlank(message = "Title is required")
    @Indexed
    private String title;

    @Indexed
    private List<String> authors;

    private String publisher;

    private Integer publicationYear;

    @Indexed
    private List<String> genres;

    @Positive(message = "Price must be positive")
    private Double price;

    @Positive(message = "Rental price must be positive")
    private Double rentalPrice;

    private String description;

    @NotBlank(message = "ISBN is required")
    @Indexed(unique = true)
    private String isbn;

    private List<String> imageUrls;

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt = LocalDateTime.now();
}
