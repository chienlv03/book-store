package com.chien.catalogservice.service;

import com.chien.catalogservice.model.Book;
import com.chien.catalogservice.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final KafkaTemplate<String, Book> kafkaTemplate;
    private final FileStorageService fileStorageService;
    private final MongoTemplate mongoTemplate;

    @Override
    @Cacheable(value = "books", key = "#id")
    public Optional<Book> getBookById(String id) {
        return bookRepository.findById(id);
    }

    @Override
    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @Override
    public Book createBook(Book book) {
        book.setCreatedAt(LocalDateTime.now());
        Book savedBook = bookRepository.save(book);
        kafkaTemplate.send("book.updated", savedBook); // Publish event
        return savedBook;
    }

    @Override
    public Book updateBook(String id, Book updatedBook) {
        return bookRepository.findById(id)
                .map(book -> {
                    book.setTitle(updatedBook.getTitle());
                    book.setAuthors(updatedBook.getAuthors());
                    book.setGenres(updatedBook.getGenres());
                    book.setPrice(updatedBook.getPrice());
                    book.setRentalPrice(updatedBook.getRentalPrice());
                    book.setDescription(updatedBook.getDescription());
                    book.setIsbn(updatedBook.getIsbn());
                    book.setUpdatedAt(LocalDateTime.now());
                    Book savedBook = bookRepository.save(book);
                    kafkaTemplate.send("book.updated", savedBook);
                    return savedBook;
                })
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }

    @Override
    @CacheEvict(value = "books", key = "#id")
    public void deleteBook(String id) {
        bookRepository.deleteById(id);
//        kafkaTemplate.send("book.deleted", id); // Publish delete event
    }

    @Override
    public Page<Book> filterBooks(String title, List<String> genres, String author,
                                  Double minPrice, Double maxPrice, Pageable pageable) {

        List<Criteria> criteriaList = new ArrayList<>();

        if (title != null && !title.isEmpty()) {
            criteriaList.add(Criteria.where("title").regex(title, "i"));
        }
        if (genres != null && !genres.isEmpty()) {
            criteriaList.add(Criteria.where("genres").in(genres));
        }
        if (author != null && !author.isEmpty()) {
            criteriaList.add(Criteria.where("authors").regex(author, "i"));
        }
        if (minPrice != null && maxPrice != null) {
            criteriaList.add(Criteria.where("price").gte(minPrice).lte(maxPrice));
        }

        Query query = new Query();
        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }

        long total = mongoTemplate.count(query, Book.class);
        query.with(pageable);
        List<Book> books = mongoTemplate.find(query, Book.class);

        return new PageImpl<>(books, pageable, total);
    }
}
