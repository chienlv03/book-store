package com.chien.catalogservice.service;

import com.chien.catalogservice.client.InventoryClient;
import com.chien.catalogservice.dto.BookRequest;
import com.chien.catalogservice.dto.BookResponse;
import com.chien.catalogservice.dto.InventoryItemResponse;
import com.chien.catalogservice.model.Book;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Optional<Book> getBookById(String id);

    Page<Book> getAllBooks(Pageable pageable);

    Book getBookByIsbn(String isbn);

   BookResponse getBookDetailByIsbn(String isbn);

    List<BookResponse> getAllBooksWithInventory();

    Book createBook(BookRequest bookRequest, MultipartFile[] images);

    void deleteImages(String isbn, List<String> imageUrlsToDelete);

    Book updateBook(String id, Book updatedBook);

    void deleteBook(String id);

    Page<Book> filterBooks(String title, List<String> genres, String author, Double minPrice, Double maxPrice, Pageable pageable);

    boolean existsByIsbn(String isbn);
}
