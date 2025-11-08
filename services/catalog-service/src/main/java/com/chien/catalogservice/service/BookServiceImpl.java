package com.chien.catalogservice.service;

import com.chien.catalogservice.client.InventoryClient;
import com.chien.catalogservice.dto.BookRequest;
import com.chien.catalogservice.dto.BookResponse;
import com.chien.catalogservice.dto.InventoryItemResponse;
import com.chien.catalogservice.exception.AppException;
import com.chien.event.BookEvent;
import com.chien.catalogservice.model.Book;
import com.chien.catalogservice.repository.BookRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final MinioService minioService;
    private final MongoTemplate mongoTemplate;
    private final InventoryClient inventoryClient;

    @Value("${spring.kafka.topic.book-catalog-event}")
    private String bookCatalogEventTopic;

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
    public Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new AppException("Book not found for ISBN: " + isbn, HttpStatus.NOT_FOUND));
    }

    @Override
    public BookResponse getBookDetailByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new AppException("Book not found for ISBN: " + isbn, HttpStatus.NOT_FOUND));

        InventoryItemResponse inventory;
        try {
            inventory = inventoryClient.getInventoryByIsbn(isbn);
        } catch (FeignException e) {
            throw new AppException("Inventory not found for ISBN: " + isbn, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            throw new AppException("Error fetching inventory data", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return mapToBookResponse(book, inventory);
    }

    @Override
    public List<BookResponse> getAllBooksWithInventory() {
        List<Book> books = bookRepository.findAll();

        return books.stream().map(book -> {
            InventoryItemResponse inventory;
            try {
                inventory = inventoryClient.getInventoryByIsbn(book.getIsbn());
            } catch (Exception e) {
                throw new AppException("Failed to fetch inventory for ISBN: " + book.getIsbn(), HttpStatus.BAD_GATEWAY);
            }

            return mapToBookResponse(book, inventory);
        }).toList();
    }

    @Override
    public Book createBook(BookRequest bookRequest, MultipartFile[] images) {
        if (bookRepository.existsByIsbn(bookRequest.getIsbn())) {
            throw new AppException("ISBN already exists: " + bookRequest.getIsbn(), HttpStatus.CONFLICT);
        }

        List<String> imageUrls = minioService.uploadFiles(bookRequest.getIsbn(), images);

        Book book = Book.builder()
                .title(bookRequest.getTitle())
                .authors(bookRequest.getAuthors())
                .publisher(bookRequest.getPublisher())
                .publicationYear(bookRequest.getPublicationYear())
                .genres(bookRequest.getGenres())
                .price(bookRequest.getPrice())
                .rentalPrice(bookRequest.getRentalPrice())
                .description(bookRequest.getDescription())
                .isbn(bookRequest.getIsbn())
                .imageUrls(imageUrls)
                .createdAt(LocalDateTime.now())
                .build();

        Book savedBook = bookRepository.save(book);
//        kafkaTemplate.send("book.updated", savedBook); // Publish event
        // Gửi event: sách được tạo
        BookEvent event = new BookEvent();
        event.setIsbn(savedBook.getIsbn());
        event.setAction("CREATED");
        kafkaTemplate.send(bookCatalogEventTopic, savedBook.getIsbn(), event);
        return savedBook;
    }

    @Override
    public void deleteImages(String isbn, List<String> imageUrlsToDelete) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new AppException("Book not found for ISBN: " + isbn));

        List<String> currentImageUrls = book.getImageUrls() != null ? new ArrayList<>(book.getImageUrls()) : new ArrayList<>();
        for (String imageUrl : imageUrlsToDelete) {
            if (currentImageUrls.contains(imageUrl)) {
                minioService.deleteFile(imageUrl);
                currentImageUrls.remove(imageUrl);
            }
        }

        book.setImageUrls(currentImageUrls);
        book.setUpdatedAt(LocalDateTime.now());
        bookRepository.save(book);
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
//                    kafkaTemplate.send("book.updated", savedBook);
                    return savedBook;
                })
                .orElseThrow(() -> new AppException("Book not found"));
    }

    @Override
    @CacheEvict(value = "books", key = "#id")
    public void deleteBook(String id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new AppException("Book not found"));
//        kafkaTemplate.send("book.deleted", id); // Publish delete event
        // Gửi event: sách bị xóa
        BookEvent event = new BookEvent();
        event.setIsbn(book.getIsbn());
        event.setAction("DELETED");
        kafkaTemplate.send(bookCatalogEventTopic, book.getIsbn(), event);

        bookRepository.deleteById(id);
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

    @Override
    public boolean existsByIsbn(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    private BookResponse mapToBookResponse(Book book, InventoryItemResponse inventory) {
        if (inventory == null) {
            inventory = new InventoryItemResponse(0, 0, 0, 0);
        }

        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .authors(book.getAuthors())
                .publisher(book.getPublisher())
                .publicationYear(book.getPublicationYear())
                .genres(book.getGenres())
                .price(book.getPrice())
                .rentalPrice(book.getRentalPrice())
                .description(book.getDescription())
                .isbn(book.getIsbn())
                .imageUrls(book.getImageUrls())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .totalQuantity(inventory.getTotalQuantity())
                .availableQuantity(inventory.getAvailableQuantity())
                .soldQuantity(inventory.getSoldQuantity())
                .damagedQuantity(inventory.getDamagedQuantity())
                .build();
    }
}
