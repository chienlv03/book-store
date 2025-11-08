package com.chien.catalogservice.repository;

import com.chien.catalogservice.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends MongoRepository<Book, String> {
    boolean existsByIsbn(String isbn);

   Optional<Book> findByIsbn(String isbn);
}
