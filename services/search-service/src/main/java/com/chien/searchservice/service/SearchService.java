package com.chien.searchservice.service;

import com.chien.searchservice.book.BookDocument;
import com.chien.searchservice.repository.BookDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;
import org.springframework.data.elasticsearch.client.elc.SuggestBuilders;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final BookDocumentRepository bookDocumentRepository;
    private static final String SUGGEST_FIELD = "suggest"; // Tên trường @CompletionField
    private static final String INDEX_NAME = "books";
    private static final String SUGGESTER_NAME = "book-suggester";

    public Page<BookDocument> searchBooks(String query, Pageable pageable) {
        return bookDocumentRepository.findByTitleContainingOrDescriptionContaining(query, query, pageable);
    }

    public Page<BookDocument> filterBooks(List<String> genres, Double maxPrice, Pageable pageable) {
        return bookDocumentRepository.findByGenresInAndPriceLessThanEqual(genres, maxPrice, pageable);
    }

    public List<String> getSuggestions(String prefix) {
        var suggestBuilder = SuggestBuilders.completionSuggestion("suggest")
                .prefix(prefix)
                .skipDuplicates(true)
                .size(10);

        var nativeQuery = NativeQuery.builder()
                .withSuggest("book-suggest", suggestBuilder.build())
                .build();

        var suggest = elasticsearchOperations.suggest(nativeQuery, BookDocument.class);

        return suggest.getSuggestion("book-suggest")
                .map(s -> s.getEntries().stream()
                        .flatMap(e -> e.getOptions().stream())
                        .map(option -> option.getText())
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }
}
