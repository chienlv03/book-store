package com.chien.searchservice.listener;

import com.chien.searchservice.book.BookDocument;
import com.chien.searchservice.repository.BookDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookKafkaListener {
    private final BookDocumentRepository bookDocumentRepository;

    @KafkaListener(topics = "book.updated", groupId = "search-group")
    public void handleBookUpdated(BookDocument bookDoc) {
        bookDocumentRepository.save(bookDoc);
    }

    @KafkaListener(topics = "book.deleted", groupId = "search-group")
    public void handleBookDeleted(String id) {
        bookDocumentRepository.deleteById(id);
    }
}
