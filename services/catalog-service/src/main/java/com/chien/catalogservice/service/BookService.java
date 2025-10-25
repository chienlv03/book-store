package com.chien.catalogservice.service;

import com.chien.catalogservice.model.Book;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Optional<Book> getBookById(String id);

    Page<Book> getAllBooks(Pageable pageable);

    Book createBook(Book book);

    Book updateBook(String id, Book updatedBook);

    void deleteBook(String id);

    Page<Book> filterBooks(String title, List<String> genres, String author, Double minPrice, Double maxPrice, Pageable pageable);
}
