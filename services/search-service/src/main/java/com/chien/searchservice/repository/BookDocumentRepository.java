package com.chien.searchservice.repository;

import com.chien.searchservice.book.BookDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface BookDocumentRepository extends ElasticsearchRepository<BookDocument, String> {
    Page<BookDocument> findByTitleContainingOrDescriptionContaining(String title, String description, Pageable pageable);
    Page<BookDocument> findByGenresInAndPriceLessThanEqual(List<String> genres, Double price, Pageable pageable);
}
