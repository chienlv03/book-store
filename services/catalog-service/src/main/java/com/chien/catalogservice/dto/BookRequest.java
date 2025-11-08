package com.chien.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class BookRequest {
    @NotBlank(message = "ISBN is required")
    private String isbn;

    @NotBlank(message = "Title is required")
    private String title;

    private List<String> authors;

    private String publisher;

    private Integer publicationYear;

    private List<String> genres;

    @Positive(message = "Price must be positive")
    private Double price;

    @Positive(message = "Rental price must be positive")
    private Double rentalPrice;

    private String description;
}