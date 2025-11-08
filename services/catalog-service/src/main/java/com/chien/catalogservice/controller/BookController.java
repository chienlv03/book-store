package com.chien.catalogservice.controller;

import com.chien.catalogservice.dto.BookRequest;
import com.chien.catalogservice.dto.BookResponse;
import com.chien.catalogservice.model.Book;
import com.chien.catalogservice.service.BookService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    @GetMapping("/books")
    public ResponseEntity<Page<Book>> getAllBooks(@RequestParam(required = false) String title,
                                                  @RequestParam(required = false) List<String> genres,
                                                  @RequestParam(required = false) String author,
                                                  @RequestParam(required = false) Double minPrice,
                                                  @RequestParam(required = false) Double maxPrice,
                                                  Pageable pageable) {
        Page<Book> books = bookService.filterBooks(title, genres, author, minPrice, maxPrice, pageable);
        return ResponseEntity.ok(books);
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable String id) {
        Optional<Book> book = bookService.getBookById(id);
        return book.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Book> createBook(
            @RequestPart("book") String bookJson,
            @RequestPart(value = "images", required = false) MultipartFile[] images
    ) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        BookRequest bookRequest = mapper.readValue(bookJson, BookRequest.class);
        Book saved = bookService.createBook(bookRequest, images);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/isbn/{isbn}/images")
    public ResponseEntity<String> deleteImages(
            @PathVariable String isbn,
            @RequestBody List<String> imageUrls) {
        bookService.deleteImages(isbn, imageUrls);
        return ResponseEntity.ok("Deleted " + imageUrls.size() + " images for ISBN: " + isbn);
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable String id, @Valid @RequestBody Book book) {
        Book updated = bookService.updateBook(id, book);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable String id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/isbn/{isbn}/exists")
    public ResponseEntity<Boolean> existsByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.existsByIsbn(isbn));
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookResponse> getBookByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getBookDetailByIsbn(isbn));
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooksWithInventory() {
        return ResponseEntity.ok(bookService.getAllBooksWithInventory());
    }
}