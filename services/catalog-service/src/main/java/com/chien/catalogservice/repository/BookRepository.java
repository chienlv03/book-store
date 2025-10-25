package com.chien.catalogservice.repository;

import com.chien.catalogservice.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends MongoRepository<Book, String> {
    @Query("{ 'title': { $regex: ?0, $options: 'i' } }")
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("{ 'genres': { $in: ?0 } }")
    Page<Book> findByGenres(List<String> genres, Pageable pageable);

    @Query("{ 'authors': { $regex: ?0, $options: 'i' } }")
    Page<Book> findByAuthorsContaining(String author, Pageable pageable);

    @Query("{ 'price': { $gte: ?0, $lte: ?1 } }")
    Page<Book> findByPriceBetween(Double minPrice, Double maxPrice, Pageable pageable);
}
