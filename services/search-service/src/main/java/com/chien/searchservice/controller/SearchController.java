package com.chien.searchservice.controller;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import com.chien.searchservice.book.BookDocument;
import com.chien.searchservice.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final ElasticsearchClient elasticsearchClient;

    @GetMapping("/books")
    public ResponseEntity<Page<BookDocument>> searchBooks(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> genres,
            @RequestParam(required = false) Double maxPrice,
            Pageable pageable) {

        if (query != null && !query.isBlank()) {
            return ResponseEntity.ok(searchService.searchBooks(query, pageable));
        } else if (genres != null && maxPrice != null) {
            return ResponseEntity.ok(searchService.filterBooks(genres, maxPrice, pageable));
        }
        return ResponseEntity.ok(Page.empty(pageable));
    }

    @GetMapping("/books/suggest")
    public ResponseEntity<List<String>> suggestBooks(@RequestParam String prefix) throws Exception {
        SearchResponse<BookDocument> response = elasticsearchClient.search(s -> s
                        .index("books")
                        .suggest(su -> su
                                .suggesters("title-suggest", sug -> sug
                                        .completion(c -> c
                                                .field("suggest")
                                                .analyzer(prefix) // Sử dụng prefix thay vì text
                                                .size(5)
                                        )
                                )
                        ),
                BookDocument.class
        );

        List<String> suggestions = response.suggest()
                .get("title-suggest")
                .stream()
                .flatMap(s -> s.completion().options().stream())
                .map(CompletionSuggestOption::text)
                .collect(Collectors.toList());

        return ResponseEntity.ok(suggestions);
    }
}
